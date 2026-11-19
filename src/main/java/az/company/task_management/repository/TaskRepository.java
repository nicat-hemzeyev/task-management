package az.company.task_management.repository;

import az.company.task_management.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Integer> {

    List<TaskEntity> findAllByStatusTrue();

    Optional<TaskEntity> findByIdAndStatusTrue(Integer id);

    boolean existsByTitleIgnoreCase(String title);


    boolean existsByTitleAndIdNot(String title, Integer id);

    @Transactional
    @Modifying
    @Query("delete from TaskEntity as t where t.taskWeight>:taskWeight")
    void deleteWeight(@Param("taskWeight") String taskWeight);


    @Modifying
    @Query(value = "truncate table task_entity restart identity", nativeQuery = true)
    void deleteAll();

    List<TaskEntity> id(Integer id);
}

