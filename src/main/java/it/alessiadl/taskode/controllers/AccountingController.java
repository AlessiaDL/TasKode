package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.services.AccountingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class AccountingController {
    @Autowired
    private AccountingService accountingService;


    @PostMapping("/register")
    public ResponseEntity<User> create(@RequestBody @Valid User user) {
            User added = accountingService.registerUser(user);
            return new ResponseEntity<>(added, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAll() {
        List<User> users= accountingService.getAllUsers();
        return new ResponseEntity<>(users,HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<User>> searchByUsername(@RequestParam String username){
        List<User> result=accountingService.searchByUsername(username);
        return new ResponseEntity<>(result,HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable int id) {
            User user = accountingService.getUserById(id);
            return new ResponseEntity<>(user, HttpStatus.OK);
    }
}
