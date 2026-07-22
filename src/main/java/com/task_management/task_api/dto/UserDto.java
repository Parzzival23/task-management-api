package com.task_management.task_api.dto;



public record UserDto(Long id, String username, String email) {
    // Keep this completely empty! Java does the rest automatically.
}