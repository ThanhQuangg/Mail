package com.ntq.mailserver.dto;

import java.time.LocalDateTime;

public class DomainsDTO {
    private Integer domainId;
    private String domainName;
    private Boolean isActive;
    private LocalDateTime createdAt;

    // Getters và Setters
    public Integer getDomainId() {
        return domainId;
    }

    public void setDomainId(Integer domainId) {
        this.domainId = domainId;
    }

    public String getDomainName() {
        return domainName;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }

    public Boolean getIsActive() {
        return getActive();
    }

    public void setIsActive(Boolean isActive) {
        this.setActive(isActive);
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

