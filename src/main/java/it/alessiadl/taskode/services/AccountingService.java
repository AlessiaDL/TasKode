package it.alessiadl.taskode.services;

import it.alessiadl.taskode.entities.User;
import it.alessiadl.taskode.repositories.UserRepository;
import it.alessiadl.taskode.support.exceptions.MailUserAlreadyExistsException;
import it.alessiadl.taskode.support.exceptions.UserNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;

import java.util.List;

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

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<User> searchByUsername(String username){ return userRepository.findByUsernameContaining(username);}

    @Transactional(readOnly = true)
    public User getUserById(int id){
        return userRepository.findById(id)
            .orElseThrow(()->new UserNotFoundException(("ERROR_USER_NOT_FOUND")));}




}
