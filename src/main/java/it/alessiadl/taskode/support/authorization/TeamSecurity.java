package it.alessiadl.taskode.support.authorization;

import it.alessiadl.taskode.entities.*;
import it.alessiadl.taskode.entities.enumerations.Difficulty;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.repositories.RepoRepository;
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
    private RepoRepository repoRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private TeamRepository teamRepository;

    public boolean canCreateTask(int repoId) {
        String username = SecurityUtils.getUsername();
        Optional<Repo> repoOp = repoRepository.findById(repoId);
        if(!repoOp.isPresent()) return false;
        Repo repo=repoOp.get();
        Optional<TeamMember> memberOp = teamMemberRepository.findByUserUsernameAndTeam(username,repo.getTeam());
        if(!memberOp.isPresent()) return false;
        TeamMember member=memberOp.get();
        Role role = member.getRole();
        return !(role == Role.DEV_JUNIOR);
    }

    public boolean canAcceptTask(int taskId) {
        String username = SecurityUtils.getUsername();
        Optional<Task> taskOp = taskRepository.findByNum(taskId);
        if(!taskOp.isPresent()) return false;
        Task task=taskOp.get();
        Optional<TeamMember> memberOp= teamMemberRepository.findByUserUsernameAndTeam(username, task.getRepository().getTeam());
        if (!memberOp.isPresent()) return false;
        TeamMember member=memberOp.get();
        if (task.getDifficulty() == Difficulty.MEDIUM || task.getDifficulty() == Difficulty.HARD)
            return !(member.getRole() == Role.DEV_JUNIOR);
        return true;
    }

    public boolean isOwnerOrSenior(int teamId) {
        String username = SecurityUtils.getUsername();
        Optional<TeamMember> memberOp=teamMemberRepository.findByUserUsernameAndTeam(username,teamRepository.findById(teamId).get());
        if (!memberOp.isPresent()) return false;
        TeamMember member=memberOp.get();
        Role role = member.getRole();
        return !(role == Role.DEV_JUNIOR);
    }

    public boolean isOwner(int teamId) {
        String username = SecurityUtils.getUsername();
        Optional<TeamMember> memberOp=teamMemberRepository.findByUserUsernameAndTeam(username,teamRepository.findById(teamId).get());
        if (!memberOp.isPresent()) return false;
        TeamMember member=memberOp.get();
        Role role = member.getRole();
        return role == Role.OWNER;
    }

    public boolean isMember(int teamId) {
        String username = SecurityUtils.getUsername();
        Optional<TeamMember> memberOp=teamMemberRepository.findByUserUsernameAndTeam(username,teamRepository.findById(teamId).get());
        return memberOp.isPresent();
    }
}