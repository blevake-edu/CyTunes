package com.coms309.roundtrip.user;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    public List<User> getAllUsers(){
        return userRepo.findAll();
    }

    public void addUser(User user){
        userRepo.save(user);
    }

    public User getUser(Long id){

        Optional<User> userOptional = userRepo.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            return user;
        } else {
            return null;
        }

    }

    public User getUserEmailPassword(String email, String password){
        return userRepo.findByEmailAndPassword(email, password);
    }

    public void deleteUser(Long id){userRepo.deleteById(id);}

    public User getUserByEmail(String email){
        return userRepo.findByEmail(email);
    }

    public User getUserByUsername(String username) {return userRepo.findByUsername(username);}
}
