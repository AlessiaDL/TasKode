package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeamMemberService {
    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Transactional(readOnly=false)
    public void rejectPendingInvitation(User user, Team team){
        List<TeamMember> invitations=teamMemberRepository.findByTeamAndUser(team,user);
        if(invitations.isEmpty()) throw new RuntimeException("Invitation not found");
        teamMemberRepository.delete(invitations.get(0));
    }

    @Transactional(readOnly=false)
    public void AcceptPendingInvitation(User user, Team team){
        List<TeamMember> invitations=teamMemberRepository.findByTeamAndUser(team,user);
        if(invitations.isEmpty()) throw new RuntimeException("Invitation not found");
        TeamMember member=invitations.get(0);
        member.setRole(Role.DEV_JUNIOR);

    }

    @Transactional(readOnly=true)
    public List<TeamMember> getPendingInvitations(User user){
        return teamMemberRepository.findByUserAndRole(user, Role.PENDING);
    }



}