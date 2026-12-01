package edu.retech.service.impl;

import edu.retech.enums.AuthenticationStatus;
import edu.retech.mapper.UserViewMapper;
import edu.retech.model.Role;
import edu.retech.model.User;
import edu.retech.model.dto.AuthenticationResultDTO;
import edu.retech.model.dto.LoginDTO;
import edu.retech.model.dto.UserCreateDTO;
import edu.retech.model.dto.UserDTO;
import edu.retech.repository.RoleRepository;
import edu.retech.repository.UserRepository;
import edu.retech.repository.impl.RoleRepositoryImpl;
import edu.retech.repository.impl.UserRepositoryImpl;
import edu.retech.service.UserService;
import edu.retech.util.PasswordUtil;

import java.util.Optional;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository = new UserRepositoryImpl();
    private final RoleRepository roleRepository = new RoleRepositoryImpl();

    @Override
    public boolean createUser(UserCreateDTO userCreateDTO) {
        return false;
    }

    @Override
    public AuthenticationResultDTO authenticate(LoginDTO loginDTO) {
        final Optional<User> user = userRepository.findByUsername(loginDTO.getUsername());
        if (user.isEmpty()) {
            System.out.println("Invalid Username or Password!");
            return new AuthenticationResultDTO(
                    AuthenticationStatus.USER_NOT_FOUND,
                    "Invalid Username or Password!"
            );
        }
        final User foundUser = user.get();
        if (!foundUser.getActive()) {
            System.out.println("Your account is inactive! Please contact the administrator.");
            return new AuthenticationResultDTO(
                    AuthenticationStatus.ACCOUNT_INACTIVE,
                    "Your account is inactive! Please contact the administrator."
            );
        }
        if (!PasswordUtil.verifyPassword(loginDTO.getPassword(), foundUser.getPasswordHash())) {
            System.out.println("Invalid Username or Password!");
            return new AuthenticationResultDTO(
                    AuthenticationStatus.INVALID_PASSWORD,
                    "Invalid Username or Password!"
            );
        }
        final Optional<Role> role = roleRepository.findById(foundUser.getRoleId());
        if (role.isEmpty()) {
            throw new IllegalStateException("Role not found for user ID: " + foundUser.getUserId());
        }
        System.out.println("Authentication successful!");
        System.out.println("Role name: -" + role.get().getRoleName());
        return new AuthenticationResultDTO(
                AuthenticationStatus.SUCCESS,
                "Authentication successful!",
                UserViewMapper.toDTO(foundUser, role.get())
        );
    }

    @Override
    public Optional<UserDTO> findByUsername(String username) {
        return Optional.empty();
    }
}
