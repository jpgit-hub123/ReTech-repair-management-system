package edu.retech.repository;

import edu.retech.enums.RoleName;
import edu.retech.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUsername(String username);

    Optional<User> findById(int userId);

    boolean existsByUsernameOrEmail(String username, String email);

    int save(User user);

    List<User> findActiveUsersByRoleName(RoleName roleName);
}
