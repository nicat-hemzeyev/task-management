package az.company.task_management.controller;

import az.company.task_management.dto.request.ChanceRoleRequest;
import az.company.task_management.dto.request.RoleAssignRequest;
import az.company.task_management.service.UserRoleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-roles")
public class UserRoleController {
    private final UserRoleService service;

    public UserRoleController(UserRoleService service) {
        this.service = service;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public void addRole(@RequestBody @Valid RoleAssignRequest request) {
        service.addRole(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public void changeRole(
            @PathVariable Integer id,
            @RequestBody @Valid ChanceRoleRequest request
    ) {
        service.changeRole(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public void deleteRole(@PathVariable Integer id) {
        service.deleteRole(id);
    }
}
