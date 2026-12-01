package edu.retech.repository;

import edu.retech.model.Role;

import java.util.Optional;

public interface RoleRepository {

    Optional<Role> findById(int roleId);
}
