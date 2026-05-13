package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team,Integer> {
    List<Team> findByName(String name);
    Optional<Team> findById(int id);


}
