package com.ntq.mailserver.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmailAliasesDTO {
    private Integer aliasId;
    private UsersDTO user; // User sở hữu alias

    @NotBlank(message = "Alias email cannot be blank")
    @Email(message = "Alias email must be a valid email address")
    @Size(max = 100, message = "Alias email must not exceed 100 characters")
    private String aliasEmail;
    private String createdAt;
    private Boolean addToContacts;
    private Boolean addToSenders;
    private Boolean isReceiveOnly;


    // Getters and Setters
    public Integer getAliasId() {
        return aliasId;
    }

    public void setAliasId(Integer aliasId) {
        this.aliasId = aliasId;
    }

    public UsersDTO getUser() {
        return user;
    }

    public void setUser(UsersDTO user) {
        this.user = user;
    }

    public String getAliasEmail() {
        return aliasEmail;
    }

    public void setAliasEmail(String aliasEmail) {
        this.aliasEmail = aliasEmail;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }


    public Boolean getAddToContacts() {
        return addToContacts;
    }

    public void setAddToContacts(Boolean addToContacts) {
        this.addToContacts = addToContacts;
    }

    public Boolean getAddToSenders() {
        return addToSenders;
    }

    public void setAddToSenders(Boolean addToSenders) {
        this.addToSenders = addToSenders;
    }

    public Boolean getReceiveOnly() {
        return isReceiveOnly;
    }

    public void setReceiveOnly(Boolean receiveOnly) {
        isReceiveOnly = receiveOnly;
    }
}