package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.services.TaskService;
import it.alessiadl.taskode.services.TeamMemberService;
import it.alessiadl.taskode.services.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tasks")
public class TaskController {
    @Autowired
    private TaskService taskService;
    @Autowired
    private TeamService teamService;
    @Autowired
    private TeamMemberService teamMemberService;


}
