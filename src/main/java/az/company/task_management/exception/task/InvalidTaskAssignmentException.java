package az.company.task_management.exception.task;

public class InvalidTaskAssignmentException extends RuntimeException {
    public InvalidTaskAssignmentException(String message) {
        super(message);
    }
}
