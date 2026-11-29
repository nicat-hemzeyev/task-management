package az.company.task_management.dto.response;

import az.company.task_management.entity.enums.TaskStatus;

public record TaskSummaryResponse(
        Integer id,
        String title,
        TaskStatus taskStatus,
        UserSummaryResponse createdBy,
        UserSummaryResponse assignee
) {
}
