package com.example.gym.service;

import com.example.gym.dto.RegistrationResponse;
import com.example.gym.entity.*;
import com.example.gym.exception.BadRequestException;
import com.example.gym.exception.ConflictException;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final GymClassRepository gymClassRepository;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;

    @Transactional
    public RegistrationResponse register(String email, Long classId) {
        User member = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        GymClass gymClass = gymClassRepository.findById(classId)
            .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + classId));

        if (registrationRepository.existsByMemberIdAndGymClassIdAndStatusNot(
                member.getId(), gymClass.getId(), RegistrationStatus.CANCELLED)) {
            throw new ConflictException("Member is already registered for this class.");
        }

        Membership membership = membershipRepository
                .findFirstByUserIdAndStatus(member.getId(), MembershipStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException("Member does not have an active membership."));

        if (membership.getEndDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Membership has expired.");
        }

        long confirmedCount = registrationRepository
                .countByGymClassIdAndStatus(gymClass.getId(), RegistrationStatus.CONFIRMED);

        RegistrationStatus status = (confirmedCount < gymClass.getMaxCapacity())
                ? RegistrationStatus.CONFIRMED
                : RegistrationStatus.WAITLIST;

        if (status == RegistrationStatus.CONFIRMED && membership.getType() == MembershipType.PUNCH_CARD) {
            if (membership.getRemainingEntries() == null || membership.getRemainingEntries() <= 0) {
                throw new BadRequestException("No remaining entries on punch card.");
            }
            membership.setRemainingEntries(membership.getRemainingEntries() - 1);
            membershipRepository.save(membership);
        }

        Registration reg = Registration.builder()
                .member(member)
                .gymClass(gymClass)
                .status(status)
                .registeredAt(LocalDateTime.now())
                .build();

        return toResponse(registrationRepository.save(reg));
    }

    @Transactional
    public RegistrationResponse cancelRegistration(Long registrationId, Authentication authentication) {
        Registration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found: " + registrationId));

        assertOwnerOrAdmin(reg.getMember(), authentication);

        if (reg.getStatus() == RegistrationStatus.CANCELLED) {
            throw new ConflictException("Registration is already cancelled.");
        }

        RegistrationStatus previousStatus = reg.getStatus();
        LocalDateTime cutoff = reg.getGymClass().getStartTime().minusHours(3);
        boolean freeCancel = LocalDateTime.now().isBefore(cutoff);

        if (freeCancel && previousStatus == RegistrationStatus.CONFIRMED) {
            membershipRepository.findFirstByUserIdAndStatus(reg.getMember().getId(), MembershipStatus.ACTIVE)
                    .ifPresent(m -> {
                        if (m.getType() == MembershipType.PUNCH_CARD && m.getRemainingEntries() != null) {
                            m.setRemainingEntries(m.getRemainingEntries() + 1);
                            membershipRepository.save(m);
                        }
                    });
        }

        reg.setStatus(RegistrationStatus.CANCELLED);
        RegistrationResponse response = toResponse(registrationRepository.save(reg));

        if (previousStatus == RegistrationStatus.CONFIRMED) {
            promoteNextWaitlisted(reg.getGymClass());
        }

        return response;
    }

    private void promoteNextWaitlisted(GymClass gymClass) {
        List<Registration> waitlisted = registrationRepository
            .findByGymClassIdAndStatus(gymClass.getId(), RegistrationStatus.WAITLIST);
        if (waitlisted.isEmpty()) {
            return;
        }

        waitlisted.sort((a, b) -> a.getRegisteredAt().compareTo(b.getRegisteredAt()));

        for (Registration candidate : waitlisted) {
            Membership membership = membershipRepository
                    .findFirstByUserIdAndStatus(candidate.getMember().getId(), MembershipStatus.ACTIVE)
                    .orElse(null);
            if (membership == null || membership.getEndDate().isBefore(LocalDate.now())) {
                continue;
            }

            if (membership.getType() == MembershipType.PUNCH_CARD) {
                if (membership.getRemainingEntries() == null || membership.getRemainingEntries() <= 0) {
                    continue;
                }
                membership.setRemainingEntries(membership.getRemainingEntries() - 1);
                membershipRepository.save(membership);
            }

            candidate.setStatus(RegistrationStatus.CONFIRMED);
            registrationRepository.save(candidate);
            break;
        }
    }

    public List<RegistrationResponse> getClassRoster(Long classId) {
        if (!gymClassRepository.existsById(classId)) {
            throw new ResourceNotFoundException("Class not found: " + classId);
        }
        return registrationRepository.findByGymClassIdAndStatus(classId, RegistrationStatus.CONFIRMED)
                .stream().map(this::toResponse).toList();
    }

    public List<RegistrationResponse> getMemberRegistrations(Long memberId, Authentication authentication) {
        User target = userRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + memberId));

        assertOwnerOrAdmin(target, authentication);

        return registrationRepository.findByMemberId(memberId)
                .stream().map(this::toResponse).toList();
    }

    private void assertOwnerOrAdmin(User owner, Authentication authentication) {
        if (authentication == null) {
            throw new AccessDeniedException("Unauthenticated");
        }
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isOwner = owner.getEmail().equalsIgnoreCase(authentication.getName());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You do not have permission to access another member's registration.");
        }
    }

    private RegistrationResponse toResponse(Registration r) {
        return new RegistrationResponse(
                r.getId(), r.getMember().getId(), r.getMember().getFullName(),
                r.getGymClass().getId(), r.getGymClass().getTitle(),
                r.getStatus(), r.getRegisteredAt()
        );
    }
}