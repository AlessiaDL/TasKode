package it.alessiadl.taskode.repositories;

import it.alessiadl.taskode.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Integer> {
    List<User> findByUsername(String username);
    List<User> findByUsernameContaining(String username);
    Optional<User> findById(int id);

    Optional<User> finByEmail(String email);
    boolean existsByEmail(String email);

}
