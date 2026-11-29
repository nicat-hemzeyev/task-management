package az.company.task_management.exception;


public class UserAlreadyActivateException extends RuntimeException {
    public UserAlreadyActivateException(String message) {
        super(message);
    }
}
