package com.ntq.mailserver.dto;

public class LoginResponse {
    private String token;
    private Integer userId;
    private String username;
    private String role; // Thêm role
    private String email; // Thêm email


    public LoginResponse(String token, Integer userId, String username) {
        this.token = token;
        this.userId = userId;
        this.username = username;
    }

    public LoginResponse(String token, Integer userId, String username, String role) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public LoginResponse(String token, Integer userId, String username, String role, String email) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.email = email;
    }

    // Getters và setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}