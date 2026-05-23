package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.entities.TeamMember;
import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.entities.enumerations.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember,Integer> {

    Optional<TeamMember> findByUserAndTeam(User user,Team team);


    Optional<TeamMember> findByUserUsernameAndTeam(String username,Team team);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT tm FROM TeamMember tm WHERE tm.user.username = :username AND tm.team = :team")
    Optional<TeamMember> findByUserUsernameAndTeamWithLock(
            @Param("username") String username,
            @Param("team") Team team
    );


    List<TeamMember> findByUserUsernameAndRole(String username, Role role);
    List<TeamMember> findByUserAndRoleNot(User user, Role role);

    boolean existsByTeamAndUser(Team team, User user);
}
