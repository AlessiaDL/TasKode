package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.*;
import it.alessiadl.taskode.entities.enumerations.Difficulty;
import it.alessiadl.taskode.entities.enumerations.Priority;
import it.alessiadl.taskode.entities.enumerations.Status;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task,Integer>, JpaSpecificationExecutor<Task> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Transactional //serve per teamsecurity
    Optional<Task> findById(int id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Task> findByRepositoryId(int repoId);

    List<Task> findByAssignedToUserKeycloakIdAndStatusIn(String userId, List<Status> statuses);

    List<Task> findByRepositoryIdAndStatusIn(int repoId, List<Status> statuses);

    List<Task> findByRepositoryTeamIdAndStatusIn(int teamId, List<Status> statuses);

}
