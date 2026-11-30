package com.example.gym.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym.entity.Payment;
import com.example.gym.entity.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStatusAndPaymentDateBetween(
            PaymentStatus status, LocalDateTime start, LocalDateTime end);
}