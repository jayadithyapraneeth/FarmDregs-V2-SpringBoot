package com.springboottransition.farmdregs_v2_springboot.dto;

public class LoginResponseDTO {
    private boolean success;
    private String message;
    private String userId;
    private String username;
    private String role;

    public LoginResponseDTO(boolean success, String message, String userId, String username, String role) {
        this.success = success;
        this.message = message;
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public boolean isSuccess() { return success; }

    public String getMessage() { return message; }

    public String getUserId() { return userId; }

    public String getUsername() { return username; }

    public String getRole() { return role; }
}

