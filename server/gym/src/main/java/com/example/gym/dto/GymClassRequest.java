package com.example.gym.dto;

import java.time.LocalDateTime;

public record GymClassRequest(
        String title,
        String description,
        Long trainerId,
        LocalDateTime startTime,
        Integer durationMinutes,
        Integer maxCapacity
) {}