package az.company.task_management.controller;

import az.company.task_management.dto.request.TaskCreateRequest;
import az.company.task_management.dto.request.TaskPatchRequest;
import az.company.task_management.dto.request.TaskUpdateRequest;
import az.company.task_management.dto.response.TaskResponse;
import az.company.task_management.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;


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
    public List<TaskResponse> getAll() {
        return service.getAll();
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
    public void patch(@PathVariable Integer id , @RequestBody TaskPatchRequest request){
        service.patch(id,request);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @DeleteMapping
    public void deleteAll() {
        service.deleteAll();
    }

//    @DeleteMapping("/tt/{taskWeight}")
//    public void deleteWeight(@PathVariable String  taskWeight) {
//        service.deleteTT(taskWeight);
//    }
}
