package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.services.AccountingService;
import it.alessiadl.taskode.support.ResponseMessage;
import it.alessiadl.taskode.support.exceptions.MailUserAlreadyExistsException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@RestController
public class AccountingController {
    @Autowired
    private AccountingService accountingService;


    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid User user) {
        try {
            User added = accountingService.registerUser(user);
            return new ResponseEntity<>(added, HttpStatus.OK);
        } catch (MailUserAlreadyExistsException e) {
            return new ResponseEntity<>(new ResponseMessage("ERROR_MAIL_USER_ALREADY_EXISTS"), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/users")
    public List<User> getAll() {
        return accountingService.getAllUsers();
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchByUsername(@RequestParam String username){
        List<User> result=accountingService.searchByUsername(username);
        if(result.isEmpty()){
            return new ResponseEntity<>(new ResponseMessage("Nessun risultato"),HttpStatus.OK);
        }
        return new ResponseEntity<>(result,HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable int id) {
        try {
            User user = accountingService.getUserById(id);
            return new ResponseEntity<>(user, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ResponseMessage(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }
}
