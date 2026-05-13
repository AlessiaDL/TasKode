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

import java.util.List;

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
        List<Repo> repo = repoRepository.findById(repoId);
        if (repo.isEmpty()) return false;
        List<TeamMember> members = teamMemberRepository.findByUserUsernameAndTeam(username, repo.get(0).getTeam());
        if (members.isEmpty()) return false;
        Role role = members.get(0).getRole();
        return !(role == Role.DEV_JUNIOR);
    }

    public boolean canAcceptTask(int taskId) {
        String username = SecurityUtils.getUsername();
        List<Task> tasks = taskRepository.findByNum(taskId);
        if (tasks.isEmpty()) return false;
        Task task = tasks.get(0);
        List<TeamMember> members = teamMemberRepository.findByUserUsernameAndTeam(username, task.getRepository().getTeam());

        if (members.isEmpty()) return false;
        TeamMember member = members.get(0);
        if (task.getDifficulty() == Difficulty.MEDIUM || task.getDifficulty() == Difficulty.HARD) {
            return !(member.getRole() == Role.DEV_JUNIOR);
        }
        return true;
    }

    public boolean isOwnerOrSenior(int teamId) {
        String username = SecurityUtils.getUsername();
        List<TeamMember> members=teamMemberRepository.findByUserUsernameAndTeam(username,teamRepository.findById(teamId).get(0));
        if (members.isEmpty()) return false;
        Role role = members.get(0).getRole();
        return !(role == Role.DEV_JUNIOR);
    }

    public boolean isOwner(int teamId) {
        String username = SecurityUtils.getUsername();
        List<TeamMember> members=teamMemberRepository.findByUserUsernameAndTeam(username,teamRepository.findById(teamId).get(0));
        if (members.isEmpty()) return false;
        Role role = members.get(0).getRole();
        return role == Role.OWNER;
    }
}