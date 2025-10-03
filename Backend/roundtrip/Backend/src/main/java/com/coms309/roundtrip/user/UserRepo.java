package com.coms309.roundtrip.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    /**
     * Finds user by email and password
     * @param email
     * @param password
     * @return
     */
    User findByEmailAndPassword(String email, String password);

    /**
     * Finds user by just email
     * @param email
     * @return
     */
    User findByEmail(String email);

    User findByUsername(String username);


}
