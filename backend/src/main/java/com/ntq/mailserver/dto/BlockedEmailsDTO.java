package com.ntq.mailserver.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BlockedEmailsDTO {
    private Integer id;
    private UsersDTO user; // User sở hữu danh sách chặn

    @NotBlank(message = "Blocked email cannot be blank")
    @Email(message = "Blocked email must be a valid email address")
    @Size(max = 100, message = "Blocked email must not exceed 100 characters")
    private String blockedEmail;
    private String createdAt; // Chuỗi thời gian

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public UsersDTO getUser() {
        return user;
    }

    public void setUser(UsersDTO user) {
        this.user = user;
    }

    public String getBlockedEmail() {
        return blockedEmail;
    }

    public void setBlockedEmail(String blockedEmail) {
        this.blockedEmail = blockedEmail;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}