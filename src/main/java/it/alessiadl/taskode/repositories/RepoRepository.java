package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepoRepository extends JpaRepository<Repo,Integer> {
    List<Repo> findByUrl(String url);
    List<Repo> findByTeam(Team team);
    Optional<Repo> findById(int id);

    boolean existsByUrl(String url);
}
