package az.company.task_management.exception;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(Integer id) {
        super("Task not found exception: " + id);
    }

    public TaskNotFoundException(String message) {
        super(message);
    }
}
