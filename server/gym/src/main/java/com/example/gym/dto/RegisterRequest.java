package com.example.gym.dto;

import com.example.gym.entity.Role;

public record RegisterRequest(
        String fullName,
        String email,
        String password,
        String phone,
        Role role
) {}