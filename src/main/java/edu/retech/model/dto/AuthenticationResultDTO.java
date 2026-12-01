package edu.retech.model.dto;

import edu.retech.enums.AuthenticationStatus;

public class AuthenticationResultDTO {

    private final AuthenticationStatus status;
    private final String message;
    private final UserDTO user;

    public AuthenticationResultDTO(AuthenticationStatus status, String message) {
        this.status = status;
        this.message = message;
        this.user = null;
    }

    public AuthenticationResultDTO(AuthenticationStatus status, String message, UserDTO user) {
        this.status = status;
        this.message = message;
        this.user = user;
    }

    public AuthenticationStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public UserDTO getUser() {
        return user;
    }
}
