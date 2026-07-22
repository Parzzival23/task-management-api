package com.task_management.task_api.dto;

 public record TaskDto (
      Long id,
      String title,
      String status,
      Integer priority,
      Long userId
) {}

