package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.History;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoryRepository extends JpaRepository<History, Integer>, JpaSpecificationExecutor<History> {
    List<History> findByUsernameOrderByCreatedAtDesc(String username);
}
