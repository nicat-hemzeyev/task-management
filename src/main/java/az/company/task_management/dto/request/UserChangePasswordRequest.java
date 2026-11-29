package az.company.task_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserChangePasswordRequest(
        @NotBlank(message = "old password not be blank")
        @Size(min = 8, message = "old password must be at least 8 characters")
        @Size(max = 64, message = "new password must be at most 64 characters")
        String oldPassword,
        @NotBlank(message = "new password not be blank")
        @Size(min = 8, message = "new password must be at least 8 characters")
        @Size(max = 64, message = "new password must be at most 64 characters")
        String newPassword,
        @NotBlank(message = "confirm password must not be blank")
        @Size(min = 8, message = "confirm password must be at leat 8 characters")
        @Size(max = 64, message = "confirm password must be at most 64 characters")
        String confirmPassword
) {
}
