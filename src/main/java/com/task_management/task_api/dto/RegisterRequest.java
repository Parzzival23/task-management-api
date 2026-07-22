package com.task_management.task_api.dto;

public record RegisterRequest(
        String username,
        String email,
        String password
) {}