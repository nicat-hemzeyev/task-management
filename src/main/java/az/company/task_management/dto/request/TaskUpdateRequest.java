package az.company.task_management.dto.request;

import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskUpdateRequest(
        @NotNull @Size(max =30)
        String title,
        String description,
        TaskStatus taskStatus ,
        TaskPriority taskPriority,
        String taskWeight,
        Boolean status
) {
}
