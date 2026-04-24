package com.ntq.mailserver.dto;

public class EmailLabelsDTO {
    private Integer labelId;
    private String labelName;
    private String createdAt;

    // Getters và Setters
    public Integer getLabelId() { return labelId; }
    public void setLabelId(Integer labelId) { this.labelId = labelId; }
    public String getLabelName() { return labelName; }
    public void setLabelName(String labelName) { this.labelName = labelName; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}