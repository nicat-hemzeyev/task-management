package az.company.task_management.dto.response;

import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;

public record TaskSummaryResponse(
        Integer id,
        String title,
        TaskStatus taskStatus,
        TaskPriority taskPriority,
        Short taskWeight,
        UserSummaryResponse createdBy,
        UserSummaryResponse assignee
) {
}
