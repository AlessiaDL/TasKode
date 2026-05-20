package it.alessiadl.taskode.support.exceptions;

public class RepoCancelledException extends RuntimeException {
    public RepoCancelledException(String message) {
        super(message);
    }
}
