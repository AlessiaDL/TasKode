package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team,Integer> {
    List<Team> findByName(String name);
    List<Team> findById(int id);
}
