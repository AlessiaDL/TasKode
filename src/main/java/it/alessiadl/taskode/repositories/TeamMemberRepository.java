package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember,Integer> {
}
