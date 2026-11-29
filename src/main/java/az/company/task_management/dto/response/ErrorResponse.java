package az.company.task_management.dto.response;

import java.time.LocalDateTime;

public record ErrorResponse(
        String path,
        String message,
        int status,
        LocalDateTime timestamp
) {
}
