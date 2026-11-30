package com.example.gym.dto;

import com.example.gym.entity.Role;

public record AuthResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        String message
) {}