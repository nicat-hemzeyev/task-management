package az.company.task_management.service;

import az.company.task_management.dto.request.ChanceTaskStatusRequest;
import az.company.task_management.dto.request.TaskCreateRequest;
import az.company.task_management.dto.request.TaskPatchRequest;
import az.company.task_management.dto.request.TaskUpdateRequest;
import az.company.task_management.dto.response.TaskPageResponse;
import az.company.task_management.dto.response.TaskResponse;
import az.company.task_management.dto.response.TaskSummaryResponse;
import az.company.task_management.entity.TaskEntity;
import az.company.task_management.entity.UserEntity;
import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;
import az.company.task_management.exception.task.*;
import az.company.task_management.mapper.TaskMapper;
import az.company.task_management.repository.TaskRepository;
import az.company.task_management.specification.TaskSpecification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepository repository;
    private final TaskMapper mapper;
    private final UserService userService;

    public TaskService(TaskRepository repository, TaskMapper mapper, UserService userService) {
        this.repository = repository;
        this.mapper = mapper;
        this.userService = userService;
    }

    public TaskPageResponse<TaskSummaryResponse> getAll(
            int pageNumber,
            int pageSize,
            TaskStatus status,
            TaskPriority priority) {

        Pageable pageable = PageRequest.of(
                pageNumber,
                pageSize,
                Sort.by(Sort.Direction.ASC, "id")
        );

        Specification<TaskEntity> specification = Specification.allOf(
                TaskSpecification.isActive(),
                TaskSpecification.hasTaskStatus(status),
                TaskSpecification.hasTaskPriority(priority)
        );

        Page<TaskEntity> page = repository.findAll(specification, pageable);
        List<TaskSummaryResponse> elements = page.getContent()
                .stream()
                .map(mapper::toSummaryResponse)
                .toList();
        return new TaskPageResponse<>(
                elements,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext()
        );
    }

    @Transactional
    public void changeAssignee(Integer id, Integer newAssigneeId) {
        TaskEntity taskEntity = getEntityById(id);

        if (taskEntity.getAssignee().getId().equals(newAssigneeId))
            throw new InvalidTaskAssignmentException("Invalid task assignment");

        if (taskEntity.getTaskStatus().equals(TaskStatus.DONE) || !taskEntity.getStatus())
            throw new InvalidTaskModificationException("Invalid task modification");

        UserEntity userEntity = userService.getEntityById(newAssigneeId);
        taskEntity.setAssignee(userEntity);

    }
    @Transactional
    public void changeTaskStatus(Integer id, ChanceTaskStatusRequest request) {
        TaskEntity entity = getEntityById(id);

        if (entity.getTaskStatus().equals(TaskStatus.DONE) || !entity.getStatus())
            throw new InvalidTaskModificationException("Invalid task assignment");

        entity.setTaskStatus(request.taskStatus());

        repository.save(entity);
    }
    @Transactional
    public void saveTask(TaskCreateRequest request) {
        log.debug("Task saving, title={}", request.title());

        UserEntity createdBy = userService.getEntityById(request.createdBy());
        UserEntity assignee = userService.getEntityById(request.assigneeId());

        if (repository.existsByTitleIgnoreCase(request.title())) {
            log.warn("Task already exists, title={}", request.title());
            throw new TaskAlreadyExistsException(request.title());
        }
        TaskEntity mapperEntity = mapper.toEntity(request);
        mapperEntity.setCreatedBy(createdBy);
        mapperEntity.setAssignee(assignee);

        TaskEntity entity = repository.save(mapperEntity);
        log.info("Task created, id={}", entity.getId());
    }

    public TaskResponse getById(Integer id) {
        TaskEntity entity = getEntityById(id);
        return mapper.toResponse(entity);
    }
    @Transactional
    public void update(Integer id, TaskUpdateRequest request) {
        log.debug("Task updating, id={}", id);
        TaskEntity entity = getEntityById(id);
        validateModifiable(entity);
        if (repository.existsByTitleIgnoreCaseAndIdNot(request.title(), id)) {
            log.warn("Task already exists, id={},title={}", id, request.title());
            throw new TaskAlreadyExistsException(request.title());
        }
        mapper.updateEntity(entity, request);
        repository.save(entity);
        log.info("Task updated id={}", id);
    }
    @Transactional
    public void patch(Integer id, TaskPatchRequest request) {
        TaskEntity entity = getEntityById(id);
        validateModifiable(entity);
        if (repository.existsByTitleIgnoreCaseAndIdNot(request.title(), id))
            throw new TaskAlreadyExistsException(request.title());
        mapper.patchEntity(entity, request);
        repository.save(entity);
    }
    @Transactional
    public void deleteById(Integer id) {
        log.debug("task deleting, id={}", id);
        TaskEntity entity = getEntityById(id);

        if (entity.getStatus().equals(false)) {
            log.warn("Task already deleted, id={}", id);
            throw new TaskAlreadyDeletedException("Task already deleted");
        }
        entity.setStatus(false);
        repository.save(entity);
        log.info("Task deleted, id={}", id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    private TaskEntity getEntityById(Integer id) {
        return repository.findByIdAndStatusTrue(id)
                .orElseThrow(() -> {
                    log.warn("Task not found, id={}", id);
                    return new TaskNotFoundException(id);
                });
    }

    private void validateModifiable(TaskEntity entity) {
        if (entity.getTaskStatus() == TaskStatus.DONE) {
            log.warn("Task modification failed id={}, taskStatus={}", entity.getId(), entity.getTaskStatus());
            throw new InvalidTaskModificationException("DONE task cannot be modified");
        }
    }
}

