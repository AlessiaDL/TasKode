package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.Repo;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

@Repository
public interface RepoRepository extends JpaRepository<Repo,Integer> {
}
