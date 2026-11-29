package az.company.task_management.specification;

import az.company.task_management.entity.TaskEntity;
import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;
import org.springframework.data.jpa.domain.Specification;

public class TaskSpecification {

    private TaskSpecification() {
    }

    public static Specification<TaskEntity> isActive() {
        return (root, query, criteriaBuilder) ->
            criteriaBuilder.isTrue(root.get("status"));
    }

    public static Specification<TaskEntity> hasTaskStatus(TaskStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null)
                return null;
            return criteriaBuilder.equal(root.get("taskStatus"), status);
        };
    }

    public static Specification<TaskEntity> hasTaskPriority(TaskPriority priority) {
        return (root, query, criteriaBuilder) -> {
            if (priority == null) return null;
            return criteriaBuilder.equal(root.get("taskPriority"), priority);
        };


    }
}
