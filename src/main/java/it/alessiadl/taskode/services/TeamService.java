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
import it.alessiadl.taskode.support.exceptions.MemberAlreadyExistsException;
import it.alessiadl.taskode.support.exceptions.MemberNonExistentException;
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

    @Transactional(readOnly = false)
    public Team createTeam(String name, User user){
        Team team=new Team();
        team.setName(name);
        teamRepository.save(team);

        TeamMember owner=new TeamMember();
        owner.setUser(user);
        owner.setTeam(team);
        owner.setRole(Role.OWNER);
        teamMemberRepository.save(owner);

        return team;
    }
    @Transactional(readOnly = false)
    public void addMember(Team team,User user) throws MemberAlreadyExistsException {
        if(teamMemberRepository.existsByTeamAndUser(team,user))
            throw new MemberAlreadyExistsException("Utente già presente");
        TeamMember member=new TeamMember();
        member.setUser(user);
        member.setTeam(team);
        member.setRole(Role.PENDING);

        teamMemberRepository.save(member);
    }
    @Transactional(readOnly = false)
    public void removeMember(Team team, User user) throws MemberNonExistentException{
        List<TeamMember> member=teamMemberRepository.findByTeamAndUser(team,user);
        if (member.isEmpty()) {
            throw new MemberNonExistentException("Utente non presente nel team");
        }
        teamMemberRepository.delete(member.get(0));
    }

    @Transactional(readOnly=false)
    public void addRepository(Team team, Repo repository){
        if (repoRepository.existsByUrl(repository.getUrl())) {
            throw new RuntimeException("Repository già utilizzata");
        }
        repository.setTeam(team);
        repoRepository.save(repository);
    }

    @Transactional(readOnly = false)
    public void changeMemberRole(Team team, User user, Role role){
        List<TeamMember> members=teamMemberRepository.findByTeamAndUser(team,user);
        if(members.isEmpty()) throw new RuntimeException("Membro non trovato nel team");
        TeamMember member=members.get(0);
        member.setRole(role);
    }

    @Transactional(readOnly = true)
    public Team getTeamById(int teamId){
        List<Team> teams=teamRepository.findById(teamId);
        if(teams.isEmpty())
            throw new RuntimeException("Team non esistente");
        return teams.get(0);
    }


}
