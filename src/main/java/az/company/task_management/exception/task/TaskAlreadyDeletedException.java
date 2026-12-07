package az.company.task_management.exception.task;

public class TaskAlreadyDeletedException extends RuntimeException {

    public TaskAlreadyDeletedException(String message) {
        super(message);
    }
}
