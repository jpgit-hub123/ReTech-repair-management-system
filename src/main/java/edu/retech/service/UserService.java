package edu.retech.service;

import edu.retech.model.dto.LoginDTO;
import edu.retech.model.dto.UserCreateDTO;
import edu.retech.model.dto.UserDTO;

import java.util.Optional;

public interface UserService {

    boolean createUser(UserCreateDTO userCreateDTO);

    Optional<UserDTO> authenticate(LoginDTO loginDTO);

    Optional<UserDTO> findByUsername(String username);
}
