package com.example.gym.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym.entity.GymClass;

public interface GymClassRepository extends JpaRepository<GymClass, Long> {
    List<GymClass> findByTitleContainingIgnoreCase(String title);
    List<GymClass> findByTrainerId(Long trainerId);
    List<GymClass> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
}