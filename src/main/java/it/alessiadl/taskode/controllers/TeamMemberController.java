package it.alessiadl.taskode.controllers;

import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.services.TeamMemberService;
import it.alessiadl.taskode.support.ResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/members")
public class TeamMemberController {
    @Autowired
    private TeamMemberService teamMemberService;

    @GetMapping("/invitations")
    @PreAuthorize("isAuthenticated() && hasAuthority('MEMBER')")
    public ResponseEntity<List<TeamMember>> getPendingInvitations(){
        List<TeamMember> invitations=teamMemberService.getPendingInvitations();
        return new ResponseEntity<>(invitations,HttpStatus.OK);
    }

    @PostMapping("/invitations/accept")
    @PreAuthorize("isAuthenticated() && hasAuthority('MEMBER')")
    public ResponseEntity<ResponseMessage> acceptPendingInvitations(@RequestParam int teamId){
        teamMemberService.acceptPendingInvitation(teamId);
        return new ResponseEntity<>(new ResponseMessage("Invito accettato correttamente"),HttpStatus.OK);
    }

    @PostMapping("/invitations/reject")
    @PreAuthorize("isAuthenticated() && hasAuthority('MEMBER')")
    public ResponseEntity<ResponseMessage> rejectPendingInvitations(@RequestParam int teamId){
        teamMemberService.rejectPendingInvitation(teamId);
        return new ResponseEntity<>(new ResponseMessage("Invito rifiutato correttamente"),HttpStatus.OK);
    }
}
