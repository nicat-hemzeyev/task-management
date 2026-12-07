package az.company.task_management.exception.user;

public class InvalidChangePasswordException extends RuntimeException {
    public InvalidChangePasswordException(String message) {
        super(message);
    }
}
