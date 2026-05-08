package it.alessiadl.taskode.support.exceptions;

public class MailUserAlreadyExistsException extends RuntimeException {
    public MailUserAlreadyExistsException(String message) {
        super(message);
    }
}
