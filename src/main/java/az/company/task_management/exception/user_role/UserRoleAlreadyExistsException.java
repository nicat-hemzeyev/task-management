package az.company.task_management.exception.user_role;

public class UserRoleAlreadyExistsException extends RuntimeException {
    public UserRoleAlreadyExistsException(String message) {
super(message);
    }
}
