package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team,Integer> {
    Optional<Team> findById(int id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Team> findByIdEquals(int id);

}
