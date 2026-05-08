package it.alessiadl.taskode.support.exceptions;

public class CancelledTaskException extends RuntimeException {
    public CancelledTaskException(String message) {
        super(message);
    }
}
