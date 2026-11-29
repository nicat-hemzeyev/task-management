package az.company.task_management.exception;

public class InvalidTaskModificationException extends RuntimeException {
    public InvalidTaskModificationException(String message) {
        super(message);
    }
}
