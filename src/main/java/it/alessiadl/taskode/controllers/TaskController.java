package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Task;
import it.alessiadl.taskode.entities.enumerations.Difficulty;
import it.alessiadl.taskode.entities.enumerations.Priority;
import it.alessiadl.taskode.entities.enumerations.Status;
import it.alessiadl.taskode.services.HistoryService;
import it.alessiadl.taskode.services.TaskService;
import it.alessiadl.taskode.support.ResponseMessage;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/teams/{teamId}/tasks")
public class TaskController {
    @Autowired
    private TaskService taskService;
    @Autowired
    private HistoryService historyService;

    @PostMapping("/{repoId}")
    @PreAuthorize("@teamSecurity.isOwnerSeniorPM(#teamId)")
    public ResponseEntity<Task> addTask(@RequestBody @Valid Task task,
                                     @PathVariable int teamId,
                                     @PathVariable int repoId){
        Task savedTask=taskService.addTask(task,repoId);
        return new ResponseEntity<>(savedTask,HttpStatus.CREATED);
    }

    @PostMapping("/{taskId}/accept")
    @PreAuthorize("@teamSecurity.canAcceptTask(#taskId)")
    public ResponseEntity<ResponseMessage> acceptTask(@PathVariable int taskId){
        taskService.acceptTask(taskId);
        return new ResponseEntity<>(new ResponseMessage("task accepted"),HttpStatus.OK);
    }

    @PostMapping("/{taskId}/review")
    @PreAuthorize("@teamSecurity.isMember(#teamId)")
    public ResponseEntity<ResponseMessage> goToReview(@PathVariable int taskId,
                                                      @PathVariable int teamId){
        taskService.goToReview(taskId);
        return new ResponseEntity<>(new ResponseMessage("task sent to review"),HttpStatus.OK);
    }

    @PostMapping("/{taskId}/approve")
    @PreAuthorize("@teamSecurity.isOwnerSeniorPM(#teamId)")
    public ResponseEntity<ResponseMessage> approveReview(@PathVariable int taskId,
                                                      @PathVariable int teamId){
        taskService.approveReview(taskId);
        return new ResponseEntity<>(new ResponseMessage("task review approved"),HttpStatus.OK);
    }

    @PostMapping("/{taskId}/reject")
    @PreAuthorize("@teamSecurity.isOwnerSeniorPM(#teamId)")
    public ResponseEntity<ResponseMessage> rejectReview(@PathVariable int taskId,
                                                         @PathVariable int teamId){
        taskService.rejectReview(taskId);
        return new ResponseEntity<>(new ResponseMessage("task review rejected"),HttpStatus.OK);
    }

    @PostMapping("/{taskId}/cancel")
    @PreAuthorize("@teamSecurity.isOwnerOrPM(#teamId)")
    public ResponseEntity<ResponseMessage> cancelTask(@PathVariable int taskId,
                                                        @PathVariable int teamId){
        taskService.cancelTask(taskId);
        return new ResponseEntity<>(new ResponseMessage("task cancelled"),HttpStatus.OK);
    }

    @GetMapping("/active")
    @PreAuthorize("@teamSecurity.isMember(#teamId)")
    public ResponseEntity<List<Task>> getActiveTasksByTeam(@PathVariable int teamId) {
        List<Task> tasks = taskService.getActiveTasksByTeam(teamId);
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }

    @GetMapping("/repo/{repoId}/active")
    @PreAuthorize("@teamSecurity.isMember(#teamId)")
    public ResponseEntity<List<Task>> getActiveTasksByRepo(@PathVariable int teamId,
                                                           @PathVariable int repoId) {
        List<Task> tasks = taskService.getActiveTasksByRepo(repoId);
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }

    @GetMapping
    @PreAuthorize("@teamSecurity.isMember(#teamId)")
    public ResponseEntity<Page<Task>> filterTasks(
            @PathVariable int teamId,
            @RequestParam(required=true) Repo repo,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(required=false) Integer expiringDays,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue="20") int size){
        Page<Task> tasks = taskService.filterTasks(repo, name, status, priority, difficulty, from, to, expiringDays, PageRequest.of(page,size));
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }




}
