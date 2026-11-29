package az.company.task_management.dto.request;

import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;
import jakarta.validation.constraints.*;

public record TaskPatchRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 40,message = "title must be at most 40 characters")
        String title,
        @NotEmpty(message = "description must not be empty")
        @Size(max = 2000, message = "description must be at most 2000 characters")
        String description,
        @NotNull(message = "task priority must not be null")
        TaskPriority taskPriority,
        @Min(value = 1, message = "weight must be at least 1")
        @Max(value = 10, message = "weight must be at most 10")
        Short taskWeight
) {
}
