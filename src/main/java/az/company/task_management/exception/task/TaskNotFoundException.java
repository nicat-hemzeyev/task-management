package az.company.task_management.exception.task;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(Integer id) {
        super("Task not found: " + id);
    }
}
