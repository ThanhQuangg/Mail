package com.ntq.mailserver.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "email_label_mapping")
public class EmailLabelMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "email_id", nullable = false)
    private Emails email;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "label_id", nullable = false)
    private EmailLabels label;

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Emails getEmail() {
        return email;
    }

    public void setEmail(Emails email) {
        this.email = email;
    }

    public EmailLabels getLabel() {
        return label;
    }

    public void setLabel(EmailLabels label) {
        this.label = label;
    }
}