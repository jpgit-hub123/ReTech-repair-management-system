package edu.retech.service.impl;

import edu.retech.enums.AuthenticationStatus;
import edu.retech.enums.RoleName;
import edu.retech.mapper.UserMapper;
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
import edu.retech.util.SessionManager;

import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository = new UserRepositoryImpl();
    private final RoleRepository roleRepository = new RoleRepositoryImpl();

    @Override
    public boolean createUser(UserCreateDTO userCreateDTO) {
        if (userCreateDTO == null) {
            return false;
        }
        final UserDTO currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            return false;
        }
        if (currentUser.getRoleName() == null || currentUser.getRoleName() != RoleName.ADMIN) {
            return false;
        }
        if (userCreateDTO.getFullName() == null || userCreateDTO.getUsername() == null || userCreateDTO.getEmail()  == null
                || userCreateDTO.getPassword() == null || userCreateDTO.getRoleName() == null) {
            return false;
        }
        String fullName = userCreateDTO.getFullName().trim();
        String username = userCreateDTO.getUsername().trim();
        String email = userCreateDTO.getEmail().trim();
        String password = userCreateDTO.getPassword();
        RoleName roleName = userCreateDTO.getRoleName();
        if (fullName.isBlank() || username.isBlank() || email.isBlank() || password.isBlank()) {
            return false;
        }
        if (!fullName.matches("^[A-Za-z ]+$") || !username.matches("^[A-Za-z0-9_]{4,30}$") ||
            !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") || !password.matches(
                    "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,}$"
        )) {
            return false;
        }
        if (userRepository.existsByUsernameOrEmail(username, email)) {
            return false;
        }
        final Optional<Role> role = roleRepository.findByRoleName(roleName);
        if (role.isEmpty()) {
            return false;
        }
        userCreateDTO.setFullName(fullName);
        userCreateDTO.setUsername(username);
        userCreateDTO.setEmail(email);
        userCreateDTO.setPassword(PasswordUtil.hashPassword(password));
        int userId = userRepository.save(UserMapper.toUser(userCreateDTO, role.get()));
        return userId > 0;
    }

    @Override
    public AuthenticationResultDTO authenticate(LoginDTO loginDTO) {
        final Optional<User> user = userRepository.findByUsername(loginDTO.getUsername());
        if (user.isEmpty()) {
            return new AuthenticationResultDTO(
                    AuthenticationStatus.USER_NOT_FOUND,
                    "Invalid Username or Password!"
            );
        }
        final User foundUser = user.get();
        if (!foundUser.getActive()) {
            return new AuthenticationResultDTO(
                    AuthenticationStatus.ACCOUNT_INACTIVE,
                    "Your account is inactive! Please contact the administrator."
            );
        }
        if (!PasswordUtil.verifyPassword(loginDTO.getPassword(), foundUser.getPasswordHash())) {
            return new AuthenticationResultDTO(
                    AuthenticationStatus.INVALID_PASSWORD,
                    "Invalid Username or Password!"
            );
        }
        final Optional<Role> role = roleRepository.findById(foundUser.getRoleId());
        if (role.isEmpty()) {
            throw new IllegalStateException("Role not found for user ID: " + foundUser.getUserId());
        }
        return new AuthenticationResultDTO(
                AuthenticationStatus.SUCCESS,
                "Authentication successful!",
                UserMapper.toDTO(foundUser, role.get())
        );
    }

    @Override
    public Optional<UserDTO> findByUsername(String username) {
        return Optional.empty();
    }

    @Override
    public List<UserDTO> findActiveTechnicians() {

        Role role = roleRepository.findByRoleName(RoleName.TECHNICIAN)
                .orElseThrow(
                        () -> new IllegalStateException(
                                "Technician role not found."
                        )
                );

        List<User> activeTechnicians = userRepository.findActiveUsersByRoleName(RoleName.TECHNICIAN);

         return activeTechnicians
                .stream()
                .map(technician ->
                            UserMapper.toDTO(technician, role)
                ).toList();

    }

    @Override
    public Optional<UserDTO> findById(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid User ID."
            );
        }

        return userRepository.findById(userId)
                .map(userModel -> {
                    Role roleModel = roleRepository.findById(
                            userModel.getRoleId()
                    ).orElseThrow(() ->
                            new IllegalStateException(
                                    "Role not found for User ID: " + userId
                    ));

                    return UserMapper.toDTO(userModel, roleModel);
                });
    }
}
