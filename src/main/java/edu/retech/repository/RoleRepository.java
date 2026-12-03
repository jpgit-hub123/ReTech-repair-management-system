package edu.retech.repository;

import edu.retech.enums.RoleName;
import edu.retech.model.Role;

import java.util.Optional;

public interface RoleRepository {

    Optional<Role> findById(int roleId);

    Optional<Role> findByRoleName(RoleName roleName);
}
