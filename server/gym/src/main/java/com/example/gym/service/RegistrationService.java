package com.example.gym.service;

import com.example.gym.dto.RegistrationRequest;
import com.example.gym.dto.RegistrationResponse;
import com.example.gym.entity.*;
import com.example.gym.exception.BadRequestException;
import com.example.gym.exception.ConflictException;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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

    // Req 1: Member registers for a class
    public RegistrationResponse register(RegistrationRequest request) {
        User member = userRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + request.memberId()));
        GymClass gymClass = gymClassRepository.findById(request.classId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + request.classId()));

        if (registrationRepository.existsByMemberIdAndGymClassIdAndStatusNot(
                member.getId(), gymClass.getId(), RegistrationStatus.CANCELLED)) {
            throw new ConflictException("Member is already registered for this class.");
        }

        // Check active membership
        Membership membership = membershipRepository
                .findFirstByUserIdAndStatus(member.getId(), MembershipStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException("Member does not have an active membership."));

        if (membership.getEndDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Membership has expired.");
        }

        // Check capacity -> CONFIRMED or WAITLIST
        long confirmedCount = registrationRepository
                .countByGymClassIdAndStatus(gymClass.getId(), RegistrationStatus.CONFIRMED);

        RegistrationStatus status = (confirmedCount < gymClass.getMaxCapacity())
                ? RegistrationStatus.CONFIRMED
                : RegistrationStatus.WAITLIST;

        // Deduct punch-card entry if confirmed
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

    // Req 2: Member cancels registration (refund punch card if >= 3 hours before start)
    public RegistrationResponse cancelRegistration(Long registrationId) {
        Registration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found: " + registrationId));

        if (reg.getStatus() == RegistrationStatus.CANCELLED) {
            throw new ConflictException("Registration is already cancelled.");
        }

        LocalDateTime cutoff = reg.getGymClass().getStartTime().minusHours(3);
        boolean freeCancel = LocalDateTime.now().isBefore(cutoff);

        if (freeCancel && reg.getStatus() == RegistrationStatus.CONFIRMED) {
            membershipRepository.findFirstByUserIdAndStatus(reg.getMember().getId(), MembershipStatus.ACTIVE)
                    .ifPresent(m -> {
                        if (m.getType() == MembershipType.PUNCH_CARD && m.getRemainingEntries() != null) {
                            m.setRemainingEntries(m.getRemainingEntries() + 1);
                            membershipRepository.save(m);
                        }
                    });
        }

        reg.setStatus(RegistrationStatus.CANCELLED);
        return toResponse(registrationRepository.save(reg));
    }

    // Req 3: Trainer views live list of registered members for a class
    public List<RegistrationResponse> getClassRoster(Long classId) {
        if (!gymClassRepository.existsById(classId)) {
            throw new ResourceNotFoundException("Class not found: " + classId);
        }
        return registrationRepository.findByGymClassIdAndStatus(classId, RegistrationStatus.CONFIRMED)
                .stream().map(this::toResponse).toList();
    }

    public List<RegistrationResponse> getMemberRegistrations(Long memberId) {
        return registrationRepository.findByMemberId(memberId)
                .stream().map(this::toResponse).toList();
    }

    private RegistrationResponse toResponse(Registration r) {
        return new RegistrationResponse(
                r.getId(), r.getMember().getId(), r.getMember().getFullName(),
                r.getGymClass().getId(), r.getGymClass().getTitle(),
                r.getStatus(), r.getRegisteredAt()
        );
    }
}