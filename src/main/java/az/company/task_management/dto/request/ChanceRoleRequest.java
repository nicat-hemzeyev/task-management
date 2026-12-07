package az.company.task_management.dto.request;

import jakarta.validation.constraints.NotNull;

public record ChanceRoleRequest(
        @NotNull(message = "Role id must be null")
        Integer roleId
) {
}
