package az.company.task_management.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @NotBlank(message = "username must not be blank")
        @Size(max = 30, message = "username must be at most 30 characters")
        String username,
        @Email(message = "email format is invalid")
        @NotBlank(message = "email must not be blank")
        @Size(max = 40, message = "email must be at most 40 characters")
        String email,
        @Size(max = 40, message = "fist name must be at most 40 characters")
        String firstName,
        @Size(max = 40, message = "last name must be at most 40 characters")
        String lastName
) {
}
