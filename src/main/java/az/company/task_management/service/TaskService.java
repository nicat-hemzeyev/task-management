package az.company.task_management.service;

import az.company.task_management.dto.request.TaskCreateRequest;
import az.company.task_management.dto.request.TaskPatchRequest;
import az.company.task_management.dto.request.TaskUpdateRequest;
import az.company.task_management.dto.response.TaskResponse;
import az.company.task_management.entity.TaskEntity;
import az.company.task_management.entity.enums.TaskStatus;
import az.company.task_management.exception.InvalidTaskModificationException;
import az.company.task_management.exception.TaskAlreadyExistsException;
import az.company.task_management.exception.TaskNotFoundException;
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

    public void saveTask(TaskCreateRequest request) {
        if (repository.existsByTitleIgnoreCase(request.title())) {
            throw new TaskAlreadyExistsException(request.title());
        }
        repository.save(mapper.mapToEntity(request));
    }

    public List<TaskResponse> getAll() {
        List<TaskEntity> entity = repository.findAllByStatusTrue();
        return entity.stream()
                .map(mapper::mapToResponse)
                .toList();
    }

    public TaskResponse getById(Integer id) {
        TaskEntity entity = getEntityById(id);
        return mapper.mapToResponse(entity);
    }

    public void update(Integer id, TaskUpdateRequest request) {
        TaskEntity entity = getEntityById(id);
        if (repository.existsByTitleAndIdNot(request.title(), id)) {
            throw new TaskAlreadyExistsException(request.title());
        }
        if (entity.getTaskStatus().equals(TaskStatus.DONE) || entity.getStatus().equals(false)) {
            throw new InvalidTaskModificationException(request.title());
        }

        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setTaskStatus(request.taskStatus());
        entity.setTaskPriority(request.taskPriority());
        entity.setTaskWeight(request.taskWeight());
        repository.save(entity);
    }

    public void patch(Integer id, TaskPatchRequest request) {
        TaskEntity entity = getEntityById(id);
        if (request.title() != null && repository.existsByTitleAndIdNot(request.title(), id)) {
            entity.setTitle(request.title());
        } else
            throw new InvalidTaskModificationException(request.title());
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

    public void deleteById(Integer id) {
        TaskEntity entity = getEntityById(id);
        entity.setStatus(false);
        repository.save(entity);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    //    public void deleteTT(String taskWeight) {
//        repository.deleteWeight(taskWeight);
//    }


    private TaskEntity getEntityById(Integer id) {
        return repository.findByIdAndStatusTrue(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

    }
}
