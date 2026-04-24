package com.ntq.mailserver.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ntq.mailserver.enums.RecipientStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_recipients")
public class EmailRecipients {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "email_id", referencedColumnName = "email_id")
    private Emails email;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "recipient_id", referencedColumnName = "user_id")
    private Users recipient;

    @Column(name = "recipient_email")
    private String recipientEmail;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "recipient_type_id", nullable = false)
    private RecipientTypes recipientType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RecipientStatus status;

    @Column(name = "is_starred")
    private Boolean isStarred;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

    @Column(name = "is_spam")
    private Boolean isSpam;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public EmailRecipients(String recipientEmail, RecipientStatus status) {
        this.recipientEmail = recipientEmail;
        this.status = status;
    }

    public EmailRecipients() {}
    // Getters và Setters

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Emails getEmail() { return email; }
    public void setEmail(Emails email) { this.email = email; }
    public Users getRecipient() { return recipient; }
    public void setRecipient(Users recipient) { this.recipient = recipient; }
    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }
    public RecipientTypes getRecipientType() { return recipientType; }
    public void setRecipientType(RecipientTypes recipientType) { this.recipientType = recipientType; }
    public RecipientStatus getStatus() { return status; }
    public void setStatus(RecipientStatus status) { this.status = status; }

    public Boolean getStarred() {
        return isStarred;
    }

    public void setStarred(Boolean starred) {
        isStarred = starred;
    }

    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
    }

    public Boolean getSpam() {
        return isSpam;
    }

    public void setSpam(Boolean spam) {
        isSpam = spam;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}


