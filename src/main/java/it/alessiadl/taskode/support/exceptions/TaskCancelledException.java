package it.alessiadl.taskode.support.exceptions;

public class TaskCancelledException extends RuntimeException {
    public TaskCancelledException(String message) {
        super(message);
    }
}
