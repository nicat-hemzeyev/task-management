package az.company.task_management.mapper;

import az.company.task_management.dto.request.TaskCreateRequest;
import az.company.task_management.dto.response.TaskResponse;
import az.company.task_management.entity.TaskEntity;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskEntity mapToEntity(TaskCreateRequest request) {
        TaskEntity entity = new TaskEntity();
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setTaskPriority(request.taskPriority());
        entity.setTaskWeight(request.taskWeight());
        return entity;
    }

    public TaskResponse mapToResponse(TaskEntity entity) {
        return new TaskResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getTaskStatus(),
                entity.getTaskPriority(),
                entity.getTaskWeight(),
                entity.getStatus(),
                entity.getCreatedAt());
    }
}
