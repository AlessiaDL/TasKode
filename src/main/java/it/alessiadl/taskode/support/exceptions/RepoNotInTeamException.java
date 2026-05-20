package it.alessiadl.taskode.support.exceptions;

public class RepoNotInTeamException extends RuntimeException {
    public RepoNotInTeamException(String message) {
        super(message);
    }
}
