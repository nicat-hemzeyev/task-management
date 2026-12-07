package az.company.task_management.service;

import az.company.task_management.dto.request.RoleCreateRequest;
import az.company.task_management.dto.response.RoleResponse;
import az.company.task_management.entity.RoleEntity;
import az.company.task_management.exception.role.RoleAlreadyExistsException;
import az.company.task_management.exception.role.RoleNotFoundException;
import az.company.task_management.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {
    private final RoleRepository repository;

    public RoleService(RoleRepository repository) {
        this.repository = repository;
    }

    public void save(RoleCreateRequest request) {
        String name = request.roleName().trim().toUpperCase();
        if (!name.startsWith("ROLE_")) {
            name = "ROLE_" + name;
        }

        if (repository.existsByAuthority(name)) {
            throw new RoleAlreadyExistsException("Role already exists");
        }

        RoleEntity entity = new RoleEntity();
        entity.setAuthority(name);
        repository.save(entity);
    }

    public List<RoleResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(entity -> new RoleResponse(entity.getId(), entity.getAuthority()))
                .toList();
    }

    protected RoleEntity getEntityById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException("Role not found"));
    }
}
