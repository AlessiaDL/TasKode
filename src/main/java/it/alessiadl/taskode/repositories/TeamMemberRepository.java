package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember,Integer> {

    Optional<TeamMember> findByUserAndTeam(User user,Team team);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TeamMember> findByUserUsernameAndTeam(String username,Team team);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TeamMember> findByUserIdAndTeamId(int userId,int teamId);

    List<TeamMember> findByUserUsernameAndRole(String username, Role role);

    boolean existsByTeamAndUser(Team team, User user);
}
