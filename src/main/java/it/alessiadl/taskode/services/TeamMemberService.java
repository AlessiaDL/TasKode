package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import it.alessiadl.taskode.repositories.TeamRepository;
import it.alessiadl.taskode.repositories.UserRepository;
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

    @Transactional(readOnly=false)
    public void rejectPendingInvitation(int userId,int teamId){
        User user=userRepository.getReferenceById(userId);
        Team team=teamRepository.getReferenceById(teamId);
        TeamMember invitations=teamMemberRepository.findByTeamAndUser(team,user)
                .orElseThrow(()->new RuntimeException("ERROR_INVITATION_NOT_FOUND"));
        teamMemberRepository.delete(invitations);
    }

    @Transactional(readOnly=false)
    public void AcceptPendingInvitation(int userId,int teamId){
        User user=userRepository.getReferenceById(userId);
        Team team=teamRepository.getReferenceById(teamId);
        TeamMember invitations=teamMemberRepository.findByTeamAndUser(team,user)
                .orElseThrow(()->new RuntimeException("ERROR_INVITATION_NOT_FOUND"));
        TeamMember member=invitations;
        member.setRole(Role.DEV_JUNIOR);
        teamMemberRepository.save(member);

    }

    @Transactional(readOnly=true)
    public List<TeamMember> getPendingInvitations(int userId){
        User user=userRepository.getReferenceById(userId);
        return teamMemberRepository.findByUserAndRole(user, Role.PENDING);
    }



}