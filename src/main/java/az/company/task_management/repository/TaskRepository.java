package az.company.task_management.repository;

import az.company.task_management.entity.TaskEntity;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Integer> {

   List<TaskEntity> findAllByStatusTrue();

   Optional<TaskEntity> findByIdAndStatusTrue(Integer id);


   @Modifying
   @Query (value = "truncate table task_entity restart identity", nativeQuery = true)
     void deleteAll();
}

