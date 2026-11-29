package az.company.task_management.dto.request;

import az.company.task_management.entity.enums.TaskStatus;

public record ChanceTaskStatusRequest(
        TaskStatus taskStatus
) {
}
