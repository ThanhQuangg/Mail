package com.ntq.mailserver.dto;

import com.ntq.mailserver.enums.Role;

import java.time.LocalDateTime;
import java.util.List;

public class UsersDTO {
    private Integer userId;
    private String username;
    private String password;
    private String email;
    private String alternateEmail;
    private Boolean emailVerified;
    private Role role;
    private Boolean isActive;
    private Integer officeId; // Thêm trường officeId
    private Integer positionId; // Thêm trường positionId
    private LocalDateTime createdAt;
    private String smtpPassword;
    private String refId;

    // Danh sách email đã gửi
    private List<EmailsDTO> sentEmails;

    // Danh sách email đã nhận
    private List<EmailRecipientsDTO> receivedEmails;

    // Danh sách nhóm tham gia
    private List<GroupMembersDTO> groupMemberships;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public List<EmailsDTO> getSentEmails() {
        return sentEmails;
    }

    public void setSentEmails(List<EmailsDTO> sentEmails) {
        this.sentEmails = sentEmails;
    }

    public List<EmailRecipientsDTO> getReceivedEmails() {
        return receivedEmails;
    }

    public void setReceivedEmails(List<EmailRecipientsDTO> receivedEmails) {
        this.receivedEmails = receivedEmails;
    }

    public List<GroupMembersDTO> getGroupMemberships() {
        return groupMemberships;
    }

    public void setGroupMemberships(List<GroupMembersDTO> groupMemberships) {
        this.groupMemberships = groupMemberships;
    }

    public String getAlternateEmail() {
        return alternateEmail;
    }

    public void setAlternateEmail(String alternateEmail) {
        this.alternateEmail = alternateEmail;
    }

    public Boolean getEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getOfficeId() {
        return officeId;
    }

    public void setOfficeId(Integer officeId) {
        this.officeId = officeId;
    }

    public Integer getPositionId() {
        return positionId;
    }

    public void setPositionId(Integer positionId) {
        this.positionId = positionId;
    }

    public String getSmtpPassword() {
        return smtpPassword;
    }

    public void setSmtpPassword(String smtpPassword) {
        this.smtpPassword = smtpPassword;
    }

    public String getRefId() {
        return refId;
    }

    public void setRefId(String refId) {
        this.refId = refId;
    }

    // Getters và Setters
}


