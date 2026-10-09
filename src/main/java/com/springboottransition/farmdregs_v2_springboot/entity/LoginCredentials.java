package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;

@Entity
@Table(name="logincredentials")
public class LoginCredentials {

    @Id
    @Column(name = "userid", length = 25, nullable = false)
    private String userId;

    @Column(name = "password", length = 100, nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    public LoginCredentials() {}

    public LoginCredentials(String userId, String password, Role role) {
        this.userId = userId; this.password = password; this.role = role;
    }

    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }
    public void setRole(Role role) {
        this.role = role;
    }

}
