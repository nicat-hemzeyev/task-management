package az.company.task_management.dto.response;

import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;

import java.time.LocalDateTime;

public record TaskResponse(
        Integer id,
        String title,
        String description,
        TaskStatus taskStatus,
        TaskPriority taskPriority,
        Short taskWeight,
        LocalDateTime createdAt,
        UserResponse createdBy,
        UserResponse assignee
) {
}
