package com.example.gym.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record GymClassRequest(
        @NotBlank String title,
        String description,
        @NotNull @Positive Long trainerId,
        @NotNull LocalDateTime startTime,
        @NotNull @Positive Integer durationMinutes,
        @NotNull @Positive Integer maxCapacity
) {}