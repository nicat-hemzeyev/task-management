package az.company.task_management.exception;

public class InvalidTaskModificationException extends RuntimeException {
    public InvalidTaskModificationException(String title) {
        super("Invalid Task Modification Exception: " + title);
    }
}
