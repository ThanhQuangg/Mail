package com.ntq.mailserver.dto;

public class EmailLabelMappingDTO {
    private Integer id;
    private EmailsDTO email; // Email được gắn nhãn
    private EmailLabelsDTO label; // Nhãn được gắn

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public EmailsDTO getEmail() {
        return email;
    }

    public void setEmail(EmailsDTO email) {
        this.email = email;
    }

    public EmailLabelsDTO getLabel() {
        return label;
    }

    public void setLabel(EmailLabelsDTO label) {
        this.label = label;
    }
}