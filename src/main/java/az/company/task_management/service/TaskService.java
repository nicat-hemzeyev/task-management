package az.company.task_management.service;

import az.company.task_management.dto.request.TaskCreateRequest;
import az.company.task_management.dto.request.TaskPatchRequest;
import az.company.task_management.dto.request.TaskUpdateRequest;
import az.company.task_management.dto.response.TaskResponse;
import az.company.task_management.entity.TaskEntity;
import az.company.task_management.mapper.TaskMapper;
import az.company.task_management.repository.TaskRepository;
import org.springframework.data.repository.core.support.RepositoryMethodInvocationListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository repository;
    private final TaskMapper mapper;

    public TaskService(TaskRepository repository, TaskMapper mapper, RepositoryMethodInvocationListener repositoryMethodInvocationListener) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public void create(TaskCreateRequest request) {
        repository.save(mapper.mapToEntity(request));
    }

    public List<TaskResponse> getAll() {
        List<TaskEntity> entity = repository.findAllByStatusTrue();
        return entity.stream()
                .map(mapper::mapToResponse)
                .toList();
    }

    public TaskResponse getById(Integer id) {
        return mapper.mapToResponse(repository.findByIdAndStatusTrue(id).get());
    }

    public void update(Integer id, TaskUpdateRequest request) {
        TaskEntity entity = findEntityById(id);
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setTaskStatus(request.taskStatus());
        entity.setTaskPriority(request.taskPriority());
        entity.setTaskWeight(request.taskWeight());
        repository.save(entity);
    }

    public void patch(Integer id, TaskPatchRequest request) {
        TaskEntity entity = findEntityById(id);
        if (request.title() != null) {
            entity.setTitle(request.title());
        }
        if (request.description() != null) {
            entity.setDescription(request.description());
        }
        if (request.taskStatus() != null) {
            entity.setTaskStatus(request.taskStatus());
        }
        if (request.taskPriority() != null) {
            entity.setTaskPriority(request.taskPriority());
        }
        if (request.taskWeight() != null) {
            entity.setTaskWeight(request.taskWeight());
        }
        repository.save(entity);
    }

    public void delete(Integer id) {  //hard delete
        repository.deleteById(id);
    }

    public void softDelete(Integer id) {
        TaskEntity entity = findEntityById(id);
        entity.setStatus(false);
        repository.save(entity);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    private TaskEntity findEntityById(Integer id) {
        return repository.findById(id).get();
    }
}
