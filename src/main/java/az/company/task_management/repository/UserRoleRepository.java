package az.company.task_management.repository;

import az.company.task_management.entity.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRoleEntity, Integer> {
    boolean existsByUser_IdAndRole_Id(Integer userId, Integer roleId);
}
