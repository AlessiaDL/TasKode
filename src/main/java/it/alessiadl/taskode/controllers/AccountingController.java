package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.Task;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.services.AccountingService;
import it.alessiadl.taskode.services.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class AccountingController {
    @Autowired
    private AccountingService accountingService;
    @Autowired
    private TaskService taskService;


    @PostMapping("/register")
    public ResponseEntity<User> create(@RequestBody @Valid User user) {
            User added = accountingService.registerUser(user);
            return new ResponseEntity<>(added, HttpStatus.CREATED);
    }

    @GetMapping("/me")
    public ResponseEntity<User> syncMe() {
        User user = accountingService.syncUser();
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<User>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<User> users = accountingService.getAllUsers(PageRequest.of(page, size));
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<User>> searchByUsername(
            @RequestParam String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<User> result = accountingService.searchByUsername(username, PageRequest.of(page, size));
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/{keycloakId}")
    public ResponseEntity<User> getUserByKeycloakId(@PathVariable String keycloakId) {
            User user = accountingService.getUserByKeycloakId(keycloakId);
            return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @GetMapping("/me/tasks/active")
    public ResponseEntity<List<Task>> getActiveTasks() {
        List<Task> tasks = taskService.getActiveTasks();
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }
}
