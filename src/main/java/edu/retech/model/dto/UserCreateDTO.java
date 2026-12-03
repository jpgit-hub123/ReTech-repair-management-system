package edu.retech.model.dto;

import edu.retech.enums.RoleName;

public class UserCreateDTO {

    private String fullName;
    private RoleName roleName;
    private String username;
    private String email;
    private String password;

    public UserCreateDTO() {
    }

    public UserCreateDTO(String fullName, String username, String email, String password, RoleName roleName) {
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.password = password;
        this.roleName = roleName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public RoleName getRoleName() {
        return roleName;
    }

    public void setRoleName(RoleName roleName) {
        this.roleName = roleName;
    }
}
