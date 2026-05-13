package it.alessiadl.taskode.support.exceptions;

public class TaskNotInReviewException extends RuntimeException {
    public TaskNotInReviewException(String message) {
        super(message);
    }
}
