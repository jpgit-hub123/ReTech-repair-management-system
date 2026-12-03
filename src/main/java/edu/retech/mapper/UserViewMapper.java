package edu.retech.mapper;

import edu.retech.model.Role;
import edu.retech.model.User;
import edu.retech.model.dto.UserCreateDTO;
import edu.retech.model.dto.UserDTO;

public class UserViewMapper {
    public static UserDTO toDTO(User user, Role role) {
        if (user == null || role == null) {
            return null;
        }
        return new UserDTO(
                user.getUserId(),
                user.getFullName(),
                user.getUsername(),
                user.getEmail(),
                role.getRoleName(),
                user.getActive()
        );
    }
    public static User toUser(UserCreateDTO userCreateDTO, Role role) {
        if (userCreateDTO == null || role == null) {
            return null;
        }
        return new User(
                role.getRoleId(),
                userCreateDTO.getFullName(),
                userCreateDTO.getUsername(),
                userCreateDTO.getEmail(),
                userCreateDTO.getPassword()
        );
    }
}