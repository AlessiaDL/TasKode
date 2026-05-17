package it.alessiadl.taskode.support.exceptions;

public class RepositoryCancelledException extends RuntimeException {
    public RepositoryCancelledException(String message) {
        super(message);
    }
}
