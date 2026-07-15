package it.alessiadl.taskode.support;

import it.alessiadl.taskode.support.exceptions.*;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //400 BAD REQUEST
    @ExceptionHandler({InvalidDateRangeException.class,
                        RepoNotInTeamException.class,
                        TaskNotInReviewException.class,
                        TaskNotAssignedException.class,
                        InvalidRoleChangeException.class,
                        MethodArgumentNotValidException.class})
    public ResponseEntity<ResponseMessage> handleBadRequest(Exception e){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ResponseMessage(e.getMessage()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ResponseMessage> handleConstraintViolation(ConstraintViolationException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ResponseMessage("Formato non valido: controlla i dati inseriti"));
    }

    //403 FORBIDDEN
    @ExceptionHandler({UnauthorizedTaskAccessException.class})
    public ResponseEntity<ResponseMessage> handleForbidden(RuntimeException e){
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ResponseMessage(e.getMessage()));
    }

    //404 NOT FOUND
    @ExceptionHandler({UserNotFoundException.class,
                        TeamNotFoundException.class,
                        TaskNotFoundException.class,
                        RepoNotFoundException.class,
                        MemberNotFoundException.class})
    public ResponseEntity<ResponseMessage> handleNotFound(RuntimeException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ResponseMessage(e.getMessage()));
    }

    //409 CONFLICT
    @ExceptionHandler({MemberAlreadyExistsException.class,
            RepoCancelledException.class,
            RepoUrlAlreadyExistsException.class,
            TaskAlreadyAssignedException.class,
            TaskCancelledException.class,
            TaskCompletedException.class})
    public ResponseEntity<ResponseMessage> handleConflict(RuntimeException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ResponseMessage(e.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseMessage> handleDataIntegrityViolation(DataIntegrityViolationException e){
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ResponseMessage("ERROR_DUPLICATE_RESOURCE"));
    }

    //500 HANDLER GENERICO
    @ExceptionHandler
    public ResponseEntity<ResponseMessage> handleInternalServerError(RuntimeException e){
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ResponseMessage(e.getMessage()));
    }
}
