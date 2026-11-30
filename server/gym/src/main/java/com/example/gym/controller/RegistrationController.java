package com.example.gym.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym.dto.RegistrationRequest;
import com.example.gym.dto.RegistrationResponse;
import com.example.gym.service.RegistrationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    @PostMapping
    public ResponseEntity<RegistrationResponse> register(@RequestBody RegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(registrationService.register(request));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<RegistrationResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(registrationService.cancelRegistration(id));
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<RegistrationResponse>> getByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(registrationService.getMemberRegistrations(memberId));
    }
}