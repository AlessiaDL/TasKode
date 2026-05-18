package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import it.alessiadl.taskode.repositories.TeamRepository;
import it.alessiadl.taskode.repositories.UserRepository;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeamMemberService {
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TeamRepository teamRepository;

    @Transactional
    public void rejectPendingInvitation(int teamId){
        String username= SecurityUtils.getUsername();
        Team team=teamRepository.getReferenceById(teamId);
        TeamMember invitations=teamMemberRepository.findByUserUsernameAndTeamWithLock(username,team)
                .orElseThrow(()->new RuntimeException("ERROR_INVITATION_NOT_FOUND"));
        teamMemberRepository.delete(invitations);
    }

    @Transactional
    public void acceptPendingInvitation(int teamId){
        String username= SecurityUtils.getUsername();
        Team team=teamRepository.getReferenceById(teamId);
        TeamMember invitations=teamMemberRepository.findByUserUsernameAndTeamWithLock(username,team)
                .orElseThrow(()->new RuntimeException("ERROR_INVITATION_NOT_FOUND"));
        invitations.setRole(Role.DEV_JUNIOR);
        teamMemberRepository.save(invitations);

    }

    @Transactional(readOnly=true)
    public List<TeamMember> getPendingInvitations(){
        String username= SecurityUtils.getUsername();
        return teamMemberRepository.findByUserUsernameAndRole(username, Role.PENDING);
    }



}