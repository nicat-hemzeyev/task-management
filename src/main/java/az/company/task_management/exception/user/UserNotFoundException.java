package az.company.task_management.exception.user;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Integer id) {
        super("User not found: " + id);
    }

    public UserNotFoundException(String messsage) {
        super(messsage);
    }
}
