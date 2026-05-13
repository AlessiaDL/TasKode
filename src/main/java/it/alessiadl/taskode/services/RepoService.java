package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.Repo;
import it.alessiadl.taskode.entities.Team;
import it.alessiadl.taskode.repositories.RepoRepository;
import it.alessiadl.taskode.repositories.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepoService {
    @Autowired
    private RepoRepository repoRepository;
    @Autowired
    private TeamRepository teamRepository;

    @Transactional(readOnly = false)
    public Repo addRepository(int teamId, int repoId) {
        Repo repository=repoRepository.findById(repoId)
                .orElseThrow(()->new RuntimeException("ERROR_REPOSITORY_NOT_FOUND"));
        if (repository.getTeam()!=null) {
            throw new RuntimeException("ERROR_REPOSITORY_ALREADY_USED");
        }
        Team team=teamRepository.findById(teamId)
                .orElseThrow(()->new RuntimeException("ERROR_TEAM_NOT_FOUND"));

        repository.setTeam(team);
        repoRepository.save(repository);

        return repository;
    }

    @Transactional(readOnly = true)
    public List<Repo> getRepoByTeamId(int teamId) {
        Team team=teamRepository.findById(teamId)
                .orElseThrow(()->new RuntimeException("ERROR_TEAM_NOT_FOUND"));
        List<Repo> repo=repoRepository.findByTeam(team);
        return repo;
    }

    @Transactional(readOnly = true)
    public Repo getRepoById(int repoId) {

        Repo repo = repoRepository.findById(repoId)
                .orElseThrow(()->new RuntimeException("ERROR_REPOSITORY_NOT_FOUND"));


        return repo;
    }

    @Transactional(readOnly = false)
    public void deleteRepo(int repoId) {

        Repo repo = repoRepository.findById(repoId)
                .orElseThrow(()->new RuntimeException("ERROR_REPOSITORY_NOT_FOUND"));

        repoRepository.delete(repo);
    }
}
