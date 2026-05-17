package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.Role;
import it.alessiadl.taskode.repositories.RepoRepository;
import it.alessiadl.taskode.repositories.TeamMemberRepository;
import it.alessiadl.taskode.repositories.TeamRepository;
import it.alessiadl.taskode.repositories.UserRepository;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import it.alessiadl.taskode.support.exceptions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeamService {
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RepoRepository repoRepository;

    @Transactional
    public Team createTeam(String name){
        Team team=new Team();
        team.setName(name);
        Team savedTeam=teamRepository.save(team);

        TeamMember owner=new TeamMember();
        Integer userId= SecurityUtils.getUserId();
        owner.setUser(userRepository.getReferenceById(userId));
        owner.setTeam(savedTeam);
        owner.setRole(Role.OWNER);
        teamMemberRepository.save(owner);

        return savedTeam;
    }
    @Transactional
    public void addMember(int teamId,int userId) throws MemberAlreadyExistsException {
        User user=userRepository.getReferenceById(userId);
        Team team=teamRepository.getReferenceById(teamId);
        if(teamMemberRepository.existsByTeamAndUser(team,user))
            throw new MemberAlreadyExistsException("ERROR_MEMBER_ALREADY_IN_TEAM");
        TeamMember member=new TeamMember();
        member.setUser(user);
        member.setTeam(team);
        member.setRole(Role.PENDING);

        teamMemberRepository.save(member);
    }
    @Transactional
    public void removeMember(int teamId,int userId) throws MemberNotFoundException {
        User user=userRepository.getReferenceById(userId);
        Team team=teamRepository.getReferenceById(teamId);
        TeamMember member=teamMemberRepository.findByTeamAndUser(team,user)
                .orElseThrow(()->new MemberNotFoundException("ERROR_MEMBER_NOT_FOUND"));
        teamMemberRepository.delete(member);
    }



    @Transactional
    public void changeMemberRole(int teamId,int userId,Role role){
        User user=userRepository.getReferenceById(userId);
        Team team=teamRepository.getReferenceById(teamId);
        TeamMember member=teamMemberRepository.findByTeamAndUser(team,user)
                .orElseThrow(()->new MemberNotFoundException("ERROR_MEMBER_NOT_FOUND"));
        member.setRole(role);
        teamMemberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public Team getTeamById(int teamId){
        Team team=teamRepository.findById(teamId)
                .orElseThrow(()->new MemberNotFoundException("ERROR_MEMBER_NOT_FOUND"));

        return team;
    }

    @Transactional
    public void addRepository(int teamId, String repoURL){
        if (repoRepository.existsByUrl(repoURL)) {
            throw new RuntimeException("ERROR_REPO_URL_ALREADY_EXISTS");
        }
        Repo repository=new Repo();

        repository.setUrl(repoURL);
        Team team=teamRepository.getReferenceById(teamId);
        repository.setTeam(team);

        repoRepository.save(repository);
    }

    @Transactional(readOnly = true)
    public List<Repo> getRepositoryByTeamId(int teamId) {
        Team team=teamRepository.findById(teamId)
                .orElseThrow(()->new RuntimeException("ERROR_TEAM_NOT_FOUND"));
        List<Repo> repo=repoRepository.findByTeam(team);
        return repo;
    }

    @Transactional
    public void deleteRepository(int repoId, int teamId) {
        Repo repo = repoRepository.findById(repoId)
                .orElseThrow(() -> new RuntimeException("ERROR_REPOSITORY_NOT_FOUND"));
        if(repo.getTeam().getId()!=teamId) throw new RuntimeException("ERROR_REPOSITORY_NOT_IN_TEAM");
        repoRepository.delete(repo);
    }


}
