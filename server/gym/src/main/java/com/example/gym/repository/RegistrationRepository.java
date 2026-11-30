package com.example.gym.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym.entity.Registration;
import com.example.gym.entity.RegistrationStatus;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByGymClassIdAndStatus(Long classId, RegistrationStatus status);
    List<Registration> findByMemberId(Long memberId);
    long countByGymClassIdAndStatus(Long classId, RegistrationStatus status);
    boolean existsByMemberIdAndGymClassIdAndStatusNot(Long memberId, Long classId, RegistrationStatus status);
}