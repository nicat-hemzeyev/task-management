package az.company.task_management.exception;

public class TaskAlreadyExistsException extends RuntimeException {

    public TaskAlreadyExistsException(String title){
        super("Task Already Exists: " +title);

    }
}
