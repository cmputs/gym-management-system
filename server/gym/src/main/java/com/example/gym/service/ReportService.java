package com.example.gym.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.gym.dto.RevenueReportItem;
import com.example.gym.entity.MembershipType;
import com.example.gym.entity.Payment;
import com.example.gym.entity.PaymentStatus;
import com.example.gym.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final PaymentRepository paymentRepository;

    public List<RevenueReportItem> getMonthlyRevenue(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);

        List<Payment> payments = paymentRepository
                .findByStatusAndPaymentDateBetween(PaymentStatus.APPROVED, start, end);

        Map<MembershipType, List<Payment>> grouped = payments.stream()
                .collect(Collectors.groupingBy(p -> p.getMembership().getType()));

        return grouped.entrySet().stream()
                .map(entry -> new RevenueReportItem(
                        entry.getKey(),
                        entry.getValue().stream()
                                .map(Payment::getAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add),
                        entry.getValue().size()
                ))
                .toList();
    }
}