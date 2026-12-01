package edu.retech.model.dto;

import edu.retech.enums.RoleName;

public class UserDTO {

    private int userId;
    private String fullName;
    private String username;
    private String email;
    private RoleName roleName;
    private boolean active;

    public UserDTO() {
    }

    public UserDTO(int userId, String fullName, String username, String email, RoleName roleName, boolean active) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.roleName = roleName;
        this.active = active;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
