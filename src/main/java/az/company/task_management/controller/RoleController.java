package az.company.task_management.controller;

import az.company.task_management.dto.request.RoleCreateRequest;
import az.company.task_management.dto.response.RoleResponse;
import az.company.task_management.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {
    private final RoleService service;

    public RoleController(RoleService service) {
        this.service = service;

    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public void save(@RequestBody @Valid RoleCreateRequest request) {
        service.save(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<RoleResponse> getAll() {
        return service.getAll();
    }
}
