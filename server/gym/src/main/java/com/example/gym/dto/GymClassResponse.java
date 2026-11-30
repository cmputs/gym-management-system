package com.example.gym.dto;

import java.time.LocalDateTime;

public record GymClassResponse(
        Long id,
        String title,
        String description,
        Long trainerId,
        String trainerName,
        LocalDateTime startTime,
        Integer durationMinutes,
        Integer maxCapacity,
        long currentConfirmedCount
) {}