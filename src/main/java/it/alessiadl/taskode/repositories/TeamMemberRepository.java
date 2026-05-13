package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember,Integer> {
    List<TeamMember> findByRole(Role role);
    List<TeamMember> findByUser(User user);
    List<TeamMember> findByTeam(Team team);

    Optional<TeamMember> findByTeamAndUser(Team team,User user);

    List<TeamMember> findByUserAndRole(User user, Role role);
    Optional<TeamMember> findByTeamIdAndUserId(int teamId,int userId);
    Optional<TeamMember> findByUserUsernameAndTeam(String username,Team team);

    boolean existsByTeamAndUser(Team team, User user);
}
