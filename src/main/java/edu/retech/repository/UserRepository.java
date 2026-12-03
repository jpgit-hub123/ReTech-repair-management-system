package edu.retech.repository;

import edu.retech.model.User;

import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUsername(String username);

    boolean existsByUsernameOrEmail(String username, String email);

    int save(User user);
}
