package az.company.task_management.dto.response;


public record UserResponse(
        Integer id,
        String username,
        String email,
        String firstName,
        String lastName
) {
}
