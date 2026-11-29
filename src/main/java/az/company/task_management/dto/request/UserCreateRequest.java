package az.company.task_management.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
        @NotBlank(message = "username must not be blank")
        @Size(max = 30, message = "username must be at most 30")
        String username,
        @NotBlank(message = "password must not be blank")
        @Size(min = 8, message = "password must be at least 8 characters")
        @Size(max = 64, message = "password must be at most 64 characters")
        String password,
        @Email(message = "email format is invalid")
        @NotBlank(message = "email must not be blank")
        @Size(max = 40, message = "email must be at most 40 characters")
        String email
) {
}
