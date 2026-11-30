package com.example.gym.dto;

import java.time.LocalDateTime;

import com.example.gym.entity.RegistrationStatus;

public record RegistrationResponse(
        Long id,
        Long memberId,
        String memberName,
        Long classId,
        String classTitle,
        RegistrationStatus status,
        LocalDateTime registeredAt
) {}