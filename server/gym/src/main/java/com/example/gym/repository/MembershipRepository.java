package com.example.gym.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym.entity.Membership;
import com.example.gym.entity.MembershipStatus;

public interface MembershipRepository extends JpaRepository<Membership, Long> {
    Optional<Membership> findFirstByUserIdAndStatus(Long userId, MembershipStatus status);
    List<Membership> findByUserId(Long userId);
}