package com.task_management.task_api.dto;

public record AuthRequest(
        String username,
        String password
) {}