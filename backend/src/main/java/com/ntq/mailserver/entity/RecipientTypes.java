package com.ntq.mailserver.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "recipient_types")
public class RecipientTypes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "type_name")
    private String typeName;

    @OneToMany(mappedBy = "recipientType", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmailRecipients> emailRecipients;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String type) {
        this.typeName = type;
    }

    public List<EmailRecipients> getEmailRecipients() {
        return emailRecipients;
    }

    public void setEmailRecipients(List<EmailRecipients> emailRecipients) {
        this.emailRecipients = emailRecipients;
    }
}
