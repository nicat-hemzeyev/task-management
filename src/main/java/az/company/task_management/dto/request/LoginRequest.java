package az.company.task_management.dto.request;

public record LoginRequest(
        String username,
        String password
) {
}
