package az.company.task_management.exception;

public class TaskAlreadyDeletedException extends RuntimeException {

    public TaskAlreadyDeletedException(String message) {
        super(message);
    }
}
