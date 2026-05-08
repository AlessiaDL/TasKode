package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.*;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.services.*;
import it.alessiadl.taskode.support.ResponseMessage;
import it.alessiadl.taskode.support.exceptions.MemberAlreadyExistsException;
import it.alessiadl.taskode.support.exceptions.MemberNonExistentException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/team")
public class TeamController {
    @Autowired
    private TeamService teamService;
    @Autowired
    private AccountingService accountingService;
    @Autowired
    private RepoService repoService;

    @PostMapping
    public ResponseEntity<?> createTeam(@RequestBody @Valid User user,
                                        @RequestParam String name){
        Team team= teamService.createTeam(name,user);
        return new ResponseEntity<>(team, HttpStatus.OK);
    }

    @PostMapping("/{teamId}/members")
    @PreAuthorize("@teamSecurity.isOwnerOrSenior(#teamid,#requesterId)")
    public ResponseEntity<?> addMember(@PathVariable int teamId,
                                       @RequestParam int userId,
                                       @RequestParam int requesterId) {
        try{
            User user=accountingService.getUserById(userId);
            Team team=teamService.getTeamById(teamId);
            teamService.addMember(team,user);
            return new ResponseEntity<>(new ResponseMessage("Membro aggiunto"),HttpStatus.OK);
        }catch(MemberAlreadyExistsException e){
            return new ResponseEntity<>(new ResponseMessage(e.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{teamId}/members/{userId}")
    @PreAuthorize("@teamSecurity.isOwnerOrSenior(#teamId,#requesterId)")
    public ResponseEntity<?> removeMember(@PathVariable("teamId") int teamId,
                                          @PathVariable("userId") int userId,
                                          @RequestParam int requesterId){
        try{
            User user=accountingService.getUserById(userId);
            Team team=teamService.getTeamById(teamId);
            teamService.removeMember(team,user);
            return new ResponseEntity<>(new ResponseMessage("Membro rimosso"),HttpStatus.OK);
        }catch(MemberNonExistentException e){
            return new ResponseEntity<>(new ResponseMessage(e.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/{teamId}/repository")
    @PreAuthorize("@teamSecurity.isOwner(#teamId,#requesterId)")
    public ResponseEntity<?> addRepository(@PathVariable("teamId") int teamId,
                                           @RequestParam int requesterId,
                                           @RequestParam int repoId){
        try{
            Team team=teamService.getTeamById(teamId);
            Repo repo=repoService.getRepoById(repoId);
            teamService.addRepository(team,repo);
            return new ResponseEntity<>(new ResponseMessage("Repository aggiunta"),HttpStatus.OK);
        }catch(RuntimeException e){
            return new ResponseEntity<>(new ResponseMessage(e.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/{teamId}/members/{userId}/role")
    @PreAuthorize("@teamSecurity.isOwner(#teamId, #requesterId)")
    public ResponseEntity<?> changeMemberRole(
            @PathVariable int teamId,
            @PathVariable int userId,
            @RequestParam Role role,
            @RequestParam int requesterId) {

        try {
            Team team = teamService.getTeamById(teamId);
            User user = accountingService.getUserById(userId);

            teamService.changeMemberRole(team, user, role);

            return new ResponseEntity<>(new ResponseMessage("Ruolo aggiornato"), HttpStatus.OK);

        } catch (RuntimeException e) {
            return new ResponseEntity<>(new ResponseMessage(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }



}
