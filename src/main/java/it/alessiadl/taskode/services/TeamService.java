package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.*;
import it.alessiadl.taskode.entities.enumerations.HistoryAction;
import it.alessiadl.taskode.entities.enumerations.RepoStatus;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.entities.enumerations.Status;
import it.alessiadl.taskode.repositories.*;
import it.alessiadl.taskode.support.HistoryEvent;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import it.alessiadl.taskode.support.exceptions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static it.alessiadl.taskode.entities.enumerations.Status.CANCELLED;

@Service
public class TeamService {
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RepoRepository repoRepository;
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private TeamMemberService teamMemberService;

    @Transactional
    public Team createTeam(String name){
        Team team=new Team();
        team.setName(name);
        Team savedTeam=teamRepository.save(team);

        TeamMember owner=new TeamMember();
        String keycloakId = SecurityUtils.getUserKeycloakId();
        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException("ERROR_USER_NOT_FOUND"));
        owner.setUser(user);
        owner.setTeam(savedTeam);
        owner.setRole(Role.OWNER);
        teamMemberRepository.save(owner);


        publishTeamEvent(HistoryAction.TEAM_CREATED, savedTeam.getId(), savedTeam.getName());

        return savedTeam;
    }
    @Transactional
    public void addMember(int teamId, String keycloakId) throws MemberAlreadyExistsException {

        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException("ERROR_USER_NOT_FOUND"));
        publishTeamEvent(HistoryAction.MEMBER_ADDED, teamId, "keycloakId=" + keycloakId);
        Team team=teamRepository.getReferenceById(teamId);
        Optional<TeamMember> existing = teamMemberRepository.findByUserKeycloakIdAndTeamWithLock(keycloakId, team);
        if(existing.isPresent()){
            TeamMember member = existing.get();
            if(member.getRole() != Role.REMOVED)
                throw new MemberAlreadyExistsException("ERROR_MEMBER_ALREADY_IN_TEAM");
            member.setRole(Role.PENDING);
            return;
        }
        TeamMember member=new TeamMember();
        member.setUser(user);
        member.setTeam(team);
        member.setRole(Role.PENDING);
        teamMemberRepository.save(member);
    }
    @Transactional
    public void removeMember(int teamId, String keycloakId){
        publishTeamEvent(HistoryAction.MEMBER_REMOVED, teamId, "keycloakId=" + keycloakId);
        TeamMember member = teamMemberService.validateMember(teamId, keycloakId);
        member.setRole(Role.REMOVED);
        teamMemberRepository.save(member);

        List<Task> activeTasks = taskRepository.findByAssignedToAndStatusIn(
                member, List.of(Status.TO_DO, Status.IN_PROGRESS, Status.REVIEW));
        for(Task task : activeTasks){
            task.setAssignedTo(null);
            task.setStatus(Status.TO_DO);
            taskRepository.save(task);
        }
    }



    @Transactional
    public void changeMemberRole(int teamId, String keycloakId, Role role){
        publishTeamEvent(HistoryAction.MEMBER_ROLE_CHANGED, teamId, "keycloakId=" + keycloakId + " role=" + role.name());
        List<Role> assignableRoles = List.of(Role.PROJECT_MANAGER, Role.DEV_SENIOR, Role.DEV_JUNIOR);
        if(!assignableRoles.contains(role))
            throw new InvalidRoleChangeException("ERROR_ROLE_NOT_ASSIGNABLE");
        TeamMember member=teamMemberService.validateMember(teamId, keycloakId);
        if(!assignableRoles.contains(member.getRole()))
            throw new InvalidRoleChangeException("ERROR_MEMBER_ROLE_NOT_CHANGEABLE");
        member.setRole(role);
        teamMemberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public Team getTeamById(int teamId){
        Team team=teamRepository.findById(teamId)
                .orElseThrow(()->new TeamNotFoundException("ERROR_TEAM_NOT_FOUND"));

        return team;
    }

    @Transactional
    public void addRepository(int teamId, String repoName, String repoURL){
        publishTeamEvent(HistoryAction.REPO_ADDED, teamId, repoURL);
        Team team = teamRepository.findByIdEquals(teamId)
                .orElseThrow(() -> new TeamNotFoundException("ERROR_TEAM_NOT_FOUND"));
        if (repoRepository.existsByUrl(repoURL)) {
            throw new RepoUrlAlreadyExistsException("ERROR_REPO_URL_ALREADY_EXISTS");
        }
        Repo repository=new Repo();

        repository.setName(repoName);
        repository.setUrl(repoURL);
        repository.setTeam(team);
        repository.setStatus(RepoStatus.ACTIVE);

        repoRepository.save(repository);
    }

    @Transactional(readOnly = true)
    public List<Repo> getRepositoryByTeamId(int teamId) {
        Team team=teamRepository.findById(teamId)
                .orElseThrow(()->new TeamNotFoundException("ERROR_TEAM_NOT_FOUND"));
        List<Repo> repo=repoRepository.findByTeam(team);
        return repo;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void isRepoActive(Repo repo){
        if(repo.getStatus() == RepoStatus.CANCELLED)
            throw new RepoCancelledException("ERROR_REPOSITORY_CANCELLED");
    }

    @Transactional
    public void cancelRepository(int repoId, int teamId) {
        publishTeamEvent(HistoryAction.REPO_CANCELLED, teamId, "repoId=" + repoId);
        Repo repository = repoRepository.findById(repoId)
                .orElseThrow(() -> new RepoNotFoundException("ERROR_REPOSITORY_NOT_FOUND"));
        if(repository.getTeam().getId()!=teamId) throw new RepoNotInTeamException("ERROR_REPOSITORY_NOT_IN_TEAM");
        repository.setStatus(RepoStatus.CANCELLED);
        repoRepository.save(repository);

        for(Task task : taskRepository.findByRepositoryId(repoId)){
            if(task.getStatus()!= CANCELLED && task.getStatus()!= Status.COMPLETED){
                task.setStatus(CANCELLED);
                taskRepository.save(task);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<TeamMember> getMyTeams(){
        String keycloakId = SecurityUtils.getUserKeycloakId();
        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(()->new UserNotFoundException("ERROR_USER_NOT_FOUND"));
        return teamMemberRepository.findByUserAndRoleNotIn(user, List.of(Role.PENDING, Role.REMOVED));
    }

    private void publishTeamEvent(HistoryAction action, int teamId, String details){
        eventPublisher.publishEvent(
                new HistoryEvent(
                        SecurityUtils.getUsername(),
                        action,
                        "Team",
                        teamId,
                        details));
    }




}
