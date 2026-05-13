package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.Task;
import it.alessiadl.taskode.services.TaskService;
import it.alessiadl.taskode.services.TeamMemberService;
import it.alessiadl.taskode.services.TeamService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

//@RestController
//@RequestMapping("/tasks")
public class TaskController {
    @Autowired
    private TaskService taskService;
    @Autowired
    private TeamService teamService;
    @Autowired
    private TeamMemberService teamMemberService;

    @PostMapping("/{taskId}")
    @PreAuthorize("@TeamSecurity.isOwnerOrSenior(#teamId,#assignerId)")
    public ResponseEntity<?> addTask(@RequestBody @Valid Task task,
                                     @RequestParam int repoId,
                                     @RequestParam int assignerId,
                                     @RequestParam int teamId){
        try{
            taskService.addTask(task,repoId,assignerId);
            return new ResponseEntity<>("Task creato",HttpStatus.OK);
        }catch(RuntimeException e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }

    }
    @PostMapping("/{taskId}/accept")
    public ResponseEntity<?> acceptTask(@RequestBody @Valid Task task,
                                        @RequestParam int assignedToId,
                                        @RequestParam int teamId){return new ResponseEntity<>("",HttpStatus.OK);}


}
