package com.ntq.mailserver.dto;

import java.util.List;

public class ForwardEmailRequest {
    private List<String> toEmails; // Danh sách người nhận chính (TO)
    private List<String> ccEmails; // Danh sách người nhận CC
    private List<String> bccEmails; // Danh sách người nhận BCC
    private String additionalMessage; // Lời nhắn bổ sung (tùy chọn)
    private Long signatureId;

    // Getters và Setters
    public List<String> getToEmails() {
        return toEmails;
    }

    public void setToEmails(List<String> toEmails) {
        this.toEmails = toEmails;
    }

    public List<String> getCcEmails() {
        return ccEmails;
    }

    public void setCcEmails(List<String> ccEmails) {
        this.ccEmails = ccEmails;
    }

    public List<String> getBccEmails() {
        return bccEmails;
    }

    public void setBccEmails(List<String> bccEmails) {
        this.bccEmails = bccEmails;
    }

    public String getAdditionalMessage() {
        return additionalMessage;
    }

    public void setAdditionalMessage(String additionalMessage) {
        this.additionalMessage = additionalMessage;
    }

    public Long getSignatureId() {
        return signatureId;
    }

    public void setSignatureId(Long signatureId) {
        this.signatureId = signatureId;
    }
}