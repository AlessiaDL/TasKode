package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.repositories.RepoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepoService {
    @Autowired
    private RepoRepository repoRepository;

    @Transactional(readOnly = false)
    public Repo addRepository(Team team, Repo repository) {

        if (repoRepository.existsByUrl(repository.getUrl())) {
            throw new RuntimeException("Repository già utilizzata");
        }

        repository.setTeam(team);
        repoRepository.save(repository);

        return repository;
    }

    @Transactional(readOnly = true)
    public List<Repo> getRepoByTeam(Team team) {
        return repoRepository.findByTeam(team);
    }

    @Transactional(readOnly = true)
    public Repo getRepoById(int id) {

        List<Repo> repos = repoRepository.findById(id);

        if (repos.isEmpty()) {
            throw new RuntimeException("Repo non esistente");
        }

        return repos.get(0);
    }

    @Transactional(readOnly = false)
    public void deleteRepo(int id) {

        List<Repo> repos = repoRepository.findById(id);

        if (repos.isEmpty()) {
            throw new RuntimeException("Repo non esistente");
        }

        repoRepository.delete(repos.get(0));
    }
}
