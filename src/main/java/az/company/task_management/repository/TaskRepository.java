package az.company.task_management.repository;

import az.company.task_management.entity.TaskEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Integer>,
        JpaSpecificationExecutor<TaskEntity> {

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCaseAndIdNot(String title, Integer id);

    @EntityGraph(attributePaths = {"createdBy", "assignee"})
    Optional<TaskEntity> findByIdAndStatusTrue(Integer id);

    @EntityGraph(attributePaths = {"createdBy", "assignee"})
    Page<TaskEntity> findAll(Specification<TaskEntity> specification, Pageable pageable);

    @Modifying
    @Query(value = "truncate table tasks restart identity", nativeQuery = true)
    void deleteAll();

}

