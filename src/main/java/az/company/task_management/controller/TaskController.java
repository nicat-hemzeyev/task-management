package az.company.task_management.controller;

import az.company.task_management.dto.request.ChanceTaskStatusRequest;
import az.company.task_management.dto.request.TaskCreateRequest;
import az.company.task_management.dto.request.TaskPatchRequest;
import az.company.task_management.dto.request.TaskUpdateRequest;
import az.company.task_management.dto.response.TaskPageResponse;
import az.company.task_management.dto.response.TaskResponse;
import az.company.task_management.dto.response.TaskSummaryResponse;
import az.company.task_management.entity.enums.TaskPriority;
import az.company.task_management.entity.enums.TaskStatus;
import az.company.task_management.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/v1/task")
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public void create(@Valid @RequestBody TaskCreateRequest request) {
        service.saveTask(request);
    }

    @GetMapping
    public TaskPageResponse<TaskSummaryResponse> getAll(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority) {
        return service.getAll(pageNumber, pageSize, status, priority);
    }

    @GetMapping("/{id}")
    public TaskResponse getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public void update(@PathVariable Integer id, @Valid @RequestBody TaskUpdateRequest request) {
        service.update(id, request);
    }

    @PatchMapping("/{id}")
    public void patch(@PathVariable Integer id, @Valid @RequestBody TaskPatchRequest request) {
        service.patch(id,request);
    }

    @PatchMapping("/assignee/{id}/{newAssigneeId}")
    public void changeAssignee(@PathVariable Integer id, @PathVariable Integer newAssigneeId) {
        service.changeAssignee(id, newAssigneeId);
    }

    @PatchMapping("/taskStatus/{id}")
    public void chanceTaskStatus(@PathVariable Integer id, @Valid @RequestBody ChanceTaskStatusRequest request) {
        service.chanceTaskStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @DeleteMapping
    public void deleteAll() {
        service.deleteAll();
    }

}
