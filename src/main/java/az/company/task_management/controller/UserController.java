package az.company.task_management.controller;

import az.company.task_management.dto.request.UserChangePasswordRequest;
import az.company.task_management.dto.request.UserCreateRequest;
import az.company.task_management.dto.request.UserUpdateRequest;
import az.company.task_management.dto.response.UserPageResponse;
import az.company.task_management.dto.response.UserResponse;
import az.company.task_management.dto.response.UserSummaryResponse;
import az.company.task_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void saveUser(@RequestBody @Valid UserCreateRequest request) {
        service.saveUser(request);
    }

    @GetMapping("/{id}")///task: ele edekki user id si ile user cekende onun rollarida gosterilsin
    public UserResponse getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @GetMapping
    public UserPageResponse<UserSummaryResponse> getAll(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize) {
        return service.getAll(pageNumber, pageSize);
    }

    @PutMapping("/{id}")
    public void updateUser(@PathVariable Integer id, @Valid @RequestBody UserUpdateRequest request) {
        service.updateUser(id, request);
    }

    @PatchMapping("/password/{id}")
    public void changePassword(@PathVariable Integer id, @Valid @RequestBody UserChangePasswordRequest request) {
        service.changePassword(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Integer id) {
        service.deleteUser(id);
    }

    @PatchMapping("/activate/{id}")
    public void activateUser(@PathVariable Integer id) {
        service.activateUser(id);
    }
}
