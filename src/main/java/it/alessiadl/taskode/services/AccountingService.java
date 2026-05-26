package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.repositories.UserRepository;
import it.alessiadl.taskode.support.authentication.SecurityUtils;
import it.alessiadl.taskode.support.exceptions.MailUserAlreadyExistsException;
import it.alessiadl.taskode.support.exceptions.UserNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class AccountingService {
    @Autowired
    private UserRepository userRepository;

    //DA RIVEDERE
    @Transactional
    public User registerUser(User user) throws MailUserAlreadyExistsException {
        if ( userRepository.existsByEmail(user.getEmail()) ) {
            throw new MailUserAlreadyExistsException("Email già registrata");
        }
        return userRepository.save(user);
    }

    @Transactional
    public User syncUser() {
        String keycloakId = SecurityUtils.getUserKeycloakId();
        String username = SecurityUtils.getUsername();
        String email = SecurityUtils.getEmail();

        User user = userRepository.findByKeycloakId(keycloakId)
                .orElse(new User());
        user.setKeycloakId(keycloakId);
        user.setUsername(username);
        user.setEmail(email);
        User saved=userRepository.save(user);


        return saved;
    }

    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<User> searchByUsername(String username, Pageable pageable) {
        return userRepository.findByUsernameContaining(username, pageable);
    }

    @Transactional(readOnly = true)
    public User getUserByKeycloakId(String keycloakId){
        return userRepository.findByKeycloakId(keycloakId)
            .orElseThrow(()->new UserNotFoundException("ERROR_USER_NOT_FOUND"));
    }
}
