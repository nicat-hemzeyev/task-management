package az.company.task_management.exception.user;


public class UserAlreadyActivateException extends RuntimeException {
    public UserAlreadyActivateException(String message) {
        super(message);
    }
}
