package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.Task;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.services.AccountingService;
import it.alessiadl.taskode.services.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class AccountingController {
    @Autowired
    private AccountingService accountingService;
    @Autowired
    private TaskService taskService;


    @GetMapping("/me")
    public ResponseEntity<User> syncMe() {
        User user = accountingService.syncUser();
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<User>> searchByUsername(
            @RequestParam String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<User> result = accountingService.searchByUsername(username, PageRequest.of(page, size));
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/me/tasks/active")
    public ResponseEntity<List<Task>> getActiveTasks() {
        List<Task> tasks = taskService.getActiveTasks();
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }
}
