package az.company.task_management.dto.request;

import jakarta.validation.constraints.NotNull;

public record RoleAssignRequest(
        @NotNull(message = "User id must not be null")
        Integer userId,
        @NotNull(message = "Role id must not be null")
        Integer roleId
) {
}
