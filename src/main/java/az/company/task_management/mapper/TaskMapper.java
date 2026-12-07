package az.company.task_management.mapper;

import az.company.task_management.dto.request.TaskCreateRequest;
import az.company.task_management.dto.request.TaskPatchRequest;
import az.company.task_management.dto.request.TaskUpdateRequest;
import az.company.task_management.dto.response.TaskResponse;
import az.company.task_management.dto.response.TaskSummaryResponse;
import az.company.task_management.entity.TaskEntity;
import org.springframework.stereotype.Component;


@Component
public class TaskMapper {
    private final UserMapper mapper;

    public TaskMapper(UserMapper mapper) {
        this.mapper = mapper;
    }

    public TaskEntity toEntity(TaskCreateRequest request) {
        TaskEntity entity = new TaskEntity();
        entity.setTitle(request.title().trim());
        entity.setDescription(request.description().trim());
        entity.setTaskPriority(request.taskPriority());
        entity.setTaskWeight(request.taskWeight() == null ? 0 : request.taskWeight());
        return entity;
    }

    public TaskSummaryResponse toSummaryResponse(TaskEntity entity) {
        return new TaskSummaryResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getTaskStatus(),
                entity.getTaskPriority(),
                entity.getTaskWeight(),
                mapper.toSummaryResponse(entity.getCreatedBy()),
                mapper.toSummaryResponse(entity.getAssignee())
        );
    }

    public TaskResponse toResponse(TaskEntity entity) {
        return new TaskResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getTaskStatus(),
                entity.getTaskPriority(),
                entity.getTaskWeight(),
                entity.getCreatedAt(),
                mapper.toResponse(entity.getCreatedBy()),
                mapper.toResponse(entity.getAssignee())
        );
    }

    public void updateEntity(TaskEntity entity, TaskUpdateRequest request) {
        entity.setTitle(request.title().trim());
        entity.setDescription(request.description().trim());
        entity.setTaskPriority(request.taskPriority());
        entity.setTaskWeight(request.taskWeight());
    }

    public void patchEntity(TaskEntity entity, TaskPatchRequest request) {
        if (request.title() != null) entity.setTitle(request.title().trim());
        if (request.description() != null) entity.setDescription(request.description().trim());
        if (request.taskPriority() != null) entity.setTaskPriority(request.taskPriority());
        if (request.taskWeight() != null) entity.setTaskWeight(request.taskWeight());

    }
}
