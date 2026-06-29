package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.*;
import it.alessiadl.taskode.entities.enumerations.HistoryAction;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.services.*;
import org.springframework.data.domain.Page;
import it.alessiadl.taskode.support.ResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@Validated
@RestController
@RequestMapping("/teams")
public class TeamController {
    @Autowired
    private TeamService teamService;
    @Autowired
    private HistoryService historyService;

    @PostMapping
    public ResponseEntity<Team> createTeam(@RequestParam @NotBlank @Size(max=50) String name){
        Team team= teamService.createTeam(name);
        return new ResponseEntity<>(team, HttpStatus.CREATED);
    }

    @PostMapping("/{teamId}/members/{keycloakId}")
    @PreAuthorize("@teamSecurity.isOwner(#teamId)")
    public ResponseEntity<ResponseMessage> addMember(@PathVariable int teamId,
                                       @PathVariable String keycloakId) {
            teamService.addMember(teamId, keycloakId);
            return new ResponseEntity<>(new ResponseMessage("Membro invitato con successo!"),HttpStatus.OK);
    }

    @DeleteMapping("/{teamId}/members/{keycloakId}")
    @PreAuthorize("@teamSecurity.isOwner(#teamId)")
    public ResponseEntity<ResponseMessage> removeMember(@PathVariable int teamId,
                                          @PathVariable String keycloakId){
            teamService.removeMember(teamId, keycloakId);
            return new ResponseEntity<>(new ResponseMessage("Membro rimosso"),HttpStatus.OK);
    }

    @PostMapping("/{teamId}/repositories")
    @PreAuthorize("@teamSecurity.isOwnerOrPM(#teamId)") //DA RIVEDERE -> divisione delle responsabilità non rispettata
    public ResponseEntity<ResponseMessage> addRepository(@PathVariable int teamId,
                                           @RequestParam @NotBlank @Size(max=100) String repoName,
                                           @RequestParam @NotBlank @Size(max=255) String repoURL){
            teamService.addRepository(teamId, repoName, repoURL);
            return new ResponseEntity<>(new ResponseMessage("Repository aggiunta"),HttpStatus.CREATED);

    }

    @DeleteMapping("/{teamId}/repositories")
    @PreAuthorize("@teamSecurity.isOwnerOrPM(#teamId)")
    public ResponseEntity<ResponseMessage> deleteRepository(@PathVariable int teamId,
                                                         @RequestParam int repoId){
        teamService.cancelRepository(repoId,teamId);
        return new ResponseEntity<>(new ResponseMessage("Repository eliminata dal team"),HttpStatus.OK);

    }

    @GetMapping("/{teamId}/repositories")
    @PreAuthorize("@teamSecurity.isMember(#teamId)")
    public ResponseEntity<List<Repo>> getRepositoryByTeamId(@PathVariable int teamId){
        List<Repo> repositories=teamService.getRepositoryByTeamId(teamId);
        return new ResponseEntity<>(repositories,HttpStatus.OK);

    }

    @PostMapping("/{teamId}/members/{keycloakId}/role")
    @PreAuthorize("@teamSecurity.isOwner(#teamId)")
    public ResponseEntity<ResponseMessage> changeMemberRole(
            @PathVariable int teamId,
            @PathVariable String keycloakId,
            @RequestParam Role role) {

            teamService.changeMemberRole(teamId, keycloakId, role);

            return new ResponseEntity<>(new ResponseMessage("Ruolo aggiornato correttamente"), HttpStatus.OK);
    }

    @GetMapping("/{teamId}")
    @PreAuthorize("@teamSecurity.isMember(#teamId)")
    public ResponseEntity<Team> getTeamById(@PathVariable int teamId){
        Team team=teamService.getTeamById(teamId);
        return new ResponseEntity<>(team,HttpStatus.OK);

    }

    @GetMapping("/my")
    public ResponseEntity<List<TeamMember>> getMyTeams() {
        List<TeamMember> teams = teamService.getMyTeams();
        return new ResponseEntity<>(teams, HttpStatus.OK);
    }

    @GetMapping("/{teamId}/repos/{repoId}/history")
    @PreAuthorize("@teamSecurity.isMember(#teamId)")
    public ResponseEntity<Page<History>> getRepoHistory(
            @PathVariable int teamId,
            @PathVariable int repoId,
            @RequestParam(required = false) HistoryAction action,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Boolean success,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size) {

        Page<History> history = historyService.filterHistory("Task", repoId, action, username, success, from, to,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC, "createdAt")));
        return new ResponseEntity<>(history, HttpStatus.OK);
    }

    @GetMapping("/{teamId}/history")
    @PreAuthorize("@teamSecurity.isMember(#teamId)")
    public ResponseEntity<Page<History>> getTeamHistory(
            @PathVariable int teamId,
            @RequestParam(required = false) HistoryAction action,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Boolean success,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size) {

        Page<History> history = historyService.filterHistory("Team", teamId, action, username, success, from, to, PageRequest.of(page,size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return new ResponseEntity<>(history, HttpStatus.OK);
    }



}
