package az.company.task_management.service;

import az.company.task_management.dto.request.ChanceRoleRequest;
import az.company.task_management.dto.request.RoleAssignRequest;
import az.company.task_management.entity.RoleEntity;
import az.company.task_management.entity.UserEntity;
import az.company.task_management.entity.UserRoleEntity;
import az.company.task_management.exception.user_role.UserRoleAlreadyExistsException;
import az.company.task_management.exception.user_role.UserRoleNotFoundException;
import az.company.task_management.repository.UserRoleRepository;
import org.springframework.stereotype.Service;

@Service
public class UserRoleService {
    private final UserRoleRepository repository;
    private final UserService userService;
    private final RoleService roleService;


    public UserRoleService(UserRoleRepository repository, UserService userService, RoleService roleService) {
        this.repository = repository;
        this.userService = userService;
        this.roleService = roleService;
    }

    public void addRole(RoleAssignRequest request) {
        RoleEntity roleEntity = roleService.getEntityById(request.roleId());
        UserEntity userEntity = userService.getEntityById(request.userId());

        if (repository.existsByUser_IdAndRole_Id(userEntity.getId(), roleEntity.getId())) {
            throw new UserRoleAlreadyExistsException("User already has this role");
        }
        UserRoleEntity entity = new UserRoleEntity();
        entity.setUser(userEntity);
        entity.setRole(roleEntity);
        repository.save(entity);
    }

    public void changeRole(Integer id, ChanceRoleRequest request) {
        UserRoleEntity entity = repository.findById(id)
                .orElseThrow(() -> new UserRoleNotFoundException("User role not found"));

        RoleEntity roleEntity = roleService.getEntityById(request.roleId());

        if (repository.existsByUser_IdAndRole_Id(entity.getUser().getId(), roleEntity.getId())) {
            throw new UserRoleAlreadyExistsException("User already has this role");
        }
        entity.setRole(roleEntity);
        repository.save(entity);
    }

    public void deleteRole(Integer id) {
        UserRoleEntity entity=repository.findById(id)
                .orElseThrow(()->new UserRoleNotFoundException("User role not found"));

        repository.delete(entity);
    }


}
