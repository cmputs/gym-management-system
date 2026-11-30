package com.example.gym.dto;

public record RegistrationRequest(
        Long memberId,
        Long classId
) {}