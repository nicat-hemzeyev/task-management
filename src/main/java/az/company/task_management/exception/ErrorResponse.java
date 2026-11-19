package az.company.task_management.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
        String path,
        String message,
        int status,
        LocalDateTime timestamp
) {
}
