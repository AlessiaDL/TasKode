package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Integer> {
    Page<User> findByUsernameContaining(String username, Pageable pageable);
    boolean existsByEmail(String email);
    Optional<User> findByKeycloakId(String keycloakId);
}
