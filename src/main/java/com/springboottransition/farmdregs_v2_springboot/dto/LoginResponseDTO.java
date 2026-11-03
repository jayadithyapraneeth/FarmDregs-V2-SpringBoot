package com.springboottransition.farmdregs_v2_springboot.dto;

public class LoginResponseDTO {
    private boolean success;
    private String message;
    private String userId;
    private String fullname;
    private String role;

    public LoginResponseDTO(boolean success, String message, String userId, String fullname, String role) {
        this.success = success;
        this.message = message;
        this.userId = userId;
        this.fullname = fullname;
        this.role = role;
    }

    public boolean isSuccess() { return success; }

    public String getMessage() { return message; }

    public String getUserId() { return userId; }

    public String getFullname() { return fullname; }

    public String getRole() { return role; }
}

