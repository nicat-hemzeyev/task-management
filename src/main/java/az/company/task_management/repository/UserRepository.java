package az.company.task_management.repository;

import az.company.task_management.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.awt.print.Pageable;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Integer>,
        JpaSpecificationExecutor<UserEntity> {
    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Integer id);
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Integer id);

    @EntityGraph(attributePaths = {"roles","roles.role"})
    Optional<UserEntity> findByUsernameAndIsEnabledTrue(String username);
    Optional<UserEntity> findByIdAndIsEnabledIsTrue(Integer id);

   // Page<UserEntity> findAllByIsEnabledTrue(Pageable pageable);


}
