package com.example.gym.dto;

import java.math.BigDecimal;

import com.example.gym.entity.MembershipType;

public record RevenueReportItem(
        MembershipType membershipType,
        BigDecimal totalRevenue,
        long paymentCount
) {}