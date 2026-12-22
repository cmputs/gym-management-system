package com.example.gym.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.gym.entity.MembershipType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record MembershipPaymentRequest(
        @NotNull @Positive Long userId,
        @NotNull MembershipType type,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @PositiveOrZero Integer remainingEntries,
        @NotNull @DecimalMin("0.01") BigDecimal amount
) {}