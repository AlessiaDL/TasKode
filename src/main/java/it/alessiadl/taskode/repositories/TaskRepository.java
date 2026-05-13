package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.*;
import it.alessiadl.taskode.entities.enumerations.Difficulty;
import it.alessiadl.taskode.entities.enumerations.Priority;
import it.alessiadl.taskode.entities.enumerations.Status;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task,Integer>, JpaSpecificationExecutor<Task> {
    List<Task> findByName(String name);
    List<Task> findByPriority(Priority priority);
    List<Task> findByDifficulty(Difficulty difficulty);
    List<Task> findByStatus(Status status);
    List<Task> findByRepository(Repo repository);
    Optional<Task> findByNum(int id);


    //JpaSpecificationExecutor aggiunge in automatico findAll

}
