package edu.retech.service;

import edu.retech.model.dto.AuthenticationResultDTO;
import edu.retech.model.dto.LoginDTO;
import edu.retech.model.dto.UserCreateDTO;
import edu.retech.model.dto.UserDTO;

import java.util.List;
import java.util.Optional;

public interface UserService {

    boolean createUser(UserCreateDTO userCreateDTO);

    AuthenticationResultDTO authenticate(LoginDTO loginDTO);

    Optional<UserDTO> findByUsername(String username);

    List<UserDTO> findActiveTechnicians();

    Optional<UserDTO> findById(int userId);
}


