package com.example.gym.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym.dto.MembershipPaymentRequest;
import com.example.gym.dto.MembershipPaymentResponse;
import com.example.gym.service.MembershipService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/memberships")
@RequiredArgsConstructor
public class AdminMembershipController {

    private final MembershipService membershipService;

    @PostMapping
    public ResponseEntity<MembershipPaymentResponse> create(
            @Valid @RequestBody MembershipPaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(membershipService.createMembershipWithPayment(request));
    }
}