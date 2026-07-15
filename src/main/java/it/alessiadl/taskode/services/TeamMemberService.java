package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.enumerations.HistoryAction;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import it.alessiadl.taskode.repositories.TeamRepository;
import it.alessiadl.taskode.repositories.UserRepository;
import it.alessiadl.taskode.support.HistoryEvent;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import it.alessiadl.taskode.support.exceptions.InvitationNotFoundException;
import it.alessiadl.taskode.support.exceptions.MemberNotFoundException;
import it.alessiadl.taskode.support.exceptions.TeamNotFoundException;
import it.alessiadl.taskode.support.exceptions.UserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class    TeamMemberService {
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Transactional
    public void rejectPendingInvitation(int teamId){
        publishTeamMemberEvent(HistoryAction.INVITATION_REJECTED,teamId);
        String userId= SecurityUtils.getUserKeycloakId();
        Team team=teamRepository.findById(teamId)
                .orElseThrow(()->new TeamNotFoundException("ERROR_TEAM_NOT_FOUND"));
        TeamMember invitation=teamMemberRepository.findByUserKeycloakIdAndTeamWithLock(userId,team)
                .orElseThrow(()->new InvitationNotFoundException("ERROR_INVITATION_NOT_FOUND"));
        if(invitation.getRole() != Role.PENDING)
            throw new InvitationNotFoundException("ERROR_INVITATION_NOT_FOUND");
        // problema di persistenza: se facessi remove da teamMember rimarrebbe nel contesto l'entità caricata all'interno di team. vedasi documentazione "orphan removal" a riguardo
        team.getMembers().remove(invitation);
        teamRepository.save(team);
    }

    @Transactional
    public void acceptPendingInvitation(int teamId){
        publishTeamMemberEvent(HistoryAction.INVITATION_ACCEPTED,teamId);
        String userId= SecurityUtils.getUserKeycloakId();
        Team team=teamRepository.getReferenceById(teamId);
        TeamMember invitations=teamMemberRepository.findByUserKeycloakIdAndTeamWithLock(userId,team)
                .orElseThrow(()->new InvitationNotFoundException("ERROR_INVITATION_NOT_FOUND"));
        if(invitations.getRole() != Role.PENDING)
            throw new InvitationNotFoundException("ERROR_INVITATION_NOT_FOUND");
        invitations.setRole(Role.DEV_JUNIOR);
        teamMemberRepository.save(invitations);

    }

    @Transactional(propagation = Propagation.MANDATORY)
    public TeamMember validateMember(int teamId, String keycloakId){
        userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException("ERROR_USER_NOT_FOUND"));
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException("ERROR_TEAM_NOT_FOUND"));
        return teamMemberRepository.findByUserKeycloakIdAndTeamWithLock(keycloakId, team)
                .orElseThrow(() -> new MemberNotFoundException("ERROR_NOT_MEMBER"));
    }

    @Transactional(readOnly=true)
    public List<TeamMember> getPendingInvitations(){
        String userId= SecurityUtils.getUserKeycloakId();
        return teamMemberRepository.findByUserKeycloakIdAndRole(userId, Role.PENDING);
    }

    private void publishTeamMemberEvent(HistoryAction action, int teamId){
        eventPublisher.publishEvent(
                new HistoryEvent(
                        SecurityUtils.getUsername(),
                        action,
                        "Team",
                        teamId,
                        action.name()));
    }



}