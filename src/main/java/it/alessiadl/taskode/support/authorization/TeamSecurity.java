package it.alessiadl.taskode.support.authorization;

import it.alessiadl.taskode.entities.*;
import it.alessiadl.taskode.entities.enumerations.Difficulty;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.repositories.TaskRepository;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import it.alessiadl.taskode.repositories.TeamRepository;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component("teamSecurity")
public class TeamSecurity {
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private TeamRepository teamRepository;

    public boolean canAcceptTask(int taskId) {
        String keycloakId = SecurityUtils.getUserKeycloakId();
        Optional<Task> taskOp = taskRepository.findById(taskId);
        if(!taskOp.isPresent()) return false;
        Task task=taskOp.get();
        Optional<TeamMember> memberOp= teamMemberRepository.findByUserKeycloakIdAndTeam(keycloakId, task.getRepository().getTeam());
        if (!memberOp.isPresent()) return false;
        TeamMember member=memberOp.get();
        if(member.getRole()==Role.PENDING || member.getRole()==Role.REMOVED) return false;
        if (task.getDifficulty() == Difficulty.MEDIUM || task.getDifficulty() == Difficulty.HARD)
            return member.getRole() != Role.DEV_JUNIOR;
        return true;
    }

    public boolean isOwnerOrPM(int teamId) {
        String keycloakId = SecurityUtils.getUserKeycloakId();
        Optional<Team> teamOp = teamRepository.findById(teamId);
        if (teamOp.isEmpty()) return false;
        Optional<TeamMember> memberOp=teamMemberRepository.findByUserKeycloakIdAndTeam(keycloakId,teamOp.get());
        if (!memberOp.isPresent()) return false;
        TeamMember member=memberOp.get();
        Role role = member.getRole();
        return role != Role.DEV_JUNIOR && role!=Role.DEV_SENIOR && role != Role.PENDING && role != Role.REMOVED;
    }

    public boolean isOwnerSeniorPM(int teamId) {
        String keycloakId = SecurityUtils.getUserKeycloakId();
        Optional<Team> teamOp = teamRepository.findById(teamId);
        if (teamOp.isEmpty()) return false;
        Optional<TeamMember> memberOp=teamMemberRepository.findByUserKeycloakIdAndTeam(keycloakId,teamOp.get());
        if (!memberOp.isPresent()) return false;
        TeamMember member=memberOp.get();
        Role role = member.getRole();
        return role != Role.DEV_JUNIOR && role != Role.PENDING && role != Role.REMOVED;
    }



    public boolean isOwner(int teamId) {
        String keycloakId = SecurityUtils.getUserKeycloakId();
        Optional<Team> teamOp = teamRepository.findById(teamId);
        if (teamOp.isEmpty()) return false;
        Optional<TeamMember> memberOp=teamMemberRepository.findByUserKeycloakIdAndTeam(keycloakId,teamOp.get());
        if (!memberOp.isPresent()) return false;
        TeamMember member=memberOp.get();
        Role role = member.getRole();
        return role == Role.OWNER;
    }

    public boolean isMember(int teamId) {
        String keycloakId = SecurityUtils.getUserKeycloakId();
        Optional<Team> teamOp = teamRepository.findById(teamId);
        if (teamOp.isEmpty()) return false;
        Optional<TeamMember> memberOp=teamMemberRepository.findByUserKeycloakIdAndTeam(keycloakId,teamOp.get());
        if (!memberOp.isPresent()) return false;
        Role role = memberOp.get().getRole();
        return role != Role.PENDING && role != Role.REMOVED;
    }
}