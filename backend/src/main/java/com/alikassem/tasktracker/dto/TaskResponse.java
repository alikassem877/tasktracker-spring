package com.alikassem.tasktracker.dto;

import com.alikassem.tasktracker.entity.TaskPriority;

public record TaskResponse(
        Long id,
        String title,
        TaskPriority priority,
        boolean done
) {
}