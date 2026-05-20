package it.alessiadl.taskode.support.exceptions;

public class RepoUrlAlreadyExistsException extends RuntimeException {
    public RepoUrlAlreadyExistsException(String message) {
        super(message);
    }
}
