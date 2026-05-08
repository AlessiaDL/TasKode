package it.alessiadl.taskode.support.authorization;

import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("teamSecurity")
public class TeamSecurity {
    @Autowired
    private TeamMemberRepository teamMemberRepository;

    public boolean isOwner(int teamId, int userId){
        List<TeamMember> members = teamMemberRepository.findByTeamIdAndUserId(teamId,userId);

        if(members.isEmpty()){
            return false;
        }
        return members.get(0).getRole()== Role.DEV_SENIOR || members.get(0).getRole()==Role.OWNER;
    }

    public boolean isJunior(Team team, User user){
        List<TeamMember> members = teamMemberRepository.findByTeamAndUser(team,user);
        if(members.isEmpty()){
            return false;
        }
        return members.get(0).getRole()== Role.DEV_JUNIOR;
    }

    public boolean isOwnerOrSenior(int teamId, int userId){
        List<TeamMember> members = teamMemberRepository.findByTeamIdAndUserId(teamId,userId);

        if(members.isEmpty()){
            return false;
        }
        return members.get(0).getRole()== Role.DEV_SENIOR || members.get(0).getRole()==Role.OWNER;
    }
}
