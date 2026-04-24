package com.ntq.mailserver.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_aliases")
public class EmailAliases {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "alias_id")
    private Integer aliasId;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Column(name = "alias_email", nullable = false, unique = true, length = 100)
    private String aliasEmail;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "sender_id")
    private Integer senderId;

    @Column(name = "is_receive_only", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isReceiveOnly; // Thêm trường để xác định alias chỉ dùng để nhận email

    // Getters and Setters
    public Integer getAliasId() {
        return aliasId;
    }

    public void setAliasId(Integer aliasId) {
        this.aliasId = aliasId;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public String getAliasEmail() {
        return aliasEmail;
    }

    public void setAliasEmail(String aliasEmail) {
        this.aliasEmail = aliasEmail;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }


    public Integer getSenderId() {
        return senderId;
    }

    public void setSenderId(Integer senderId) {
        this.senderId = senderId;
    }

    public Boolean getReceiveOnly() {
        return isReceiveOnly;
    }

    public void setReceiveOnly(Boolean receiveOnly) {
        isReceiveOnly = receiveOnly;
    }
}