package az.company.task_management.dto.request;

import az.company.task_management.entity.enums.TaskPriority;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record TaskCreateRequest(
        @NotNull @Size(max =30)
        String title,
        String description,
        TaskPriority taskPriority,
        String taskWeight
) {}