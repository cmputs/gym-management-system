package com.example.gym.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gym.dto.MembershipPaymentRequest;
import com.example.gym.dto.MembershipPaymentResponse;
import com.example.gym.entity.Membership;
import com.example.gym.entity.MembershipStatus;
import com.example.gym.entity.MembershipType;
import com.example.gym.entity.Payment;
import com.example.gym.entity.PaymentStatus;
import com.example.gym.exception.BadRequestException;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.repository.MembershipRepository;
import com.example.gym.repository.PaymentRepository;
import com.example.gym.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    @Transactional
    public MembershipPaymentResponse createMembershipWithPayment(MembershipPaymentRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("Membership end date must not be before its start date.");
        }
        if (request.type() == MembershipType.PUNCH_CARD
                && (request.remainingEntries() == null || request.remainingEntries() <= 0)) {
            throw new BadRequestException("Punch-card memberships require remaining entries.");
        }

        var user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));
        Membership membership = membershipRepository.save(Membership.builder()
                .user(user)
                .type(request.type())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .remainingEntries(request.type() == MembershipType.PUNCH_CARD ? request.remainingEntries() : null)
                .status(MembershipStatus.ACTIVE)
                .build());

        Payment payment = paymentRepository.save(Payment.builder()
                .membership(membership)
                .amount(request.amount())
                .paymentDate(LocalDateTime.now())
                .status(PaymentStatus.APPROVED)
                .build());

        return new MembershipPaymentResponse(membership.getId(), payment.getId());
    }
}