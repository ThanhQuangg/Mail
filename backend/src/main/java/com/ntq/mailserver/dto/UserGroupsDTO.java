package com.ntq.mailserver.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserGroupsDTO {
    private Integer groupId;
    private String groupName;
    private List<Integer> memberIds; // Danh sách ID thành viên trong nhóm
    private List<String> memberUsernames; // Danh sách tên thành viên
    private List<String> memberEmails; // Thêm danh sách email thành viên
    private List<String> externalEmails = new ArrayList<>(); // Thêm danh sách externalEmails
    private LocalDateTime createdAt;
    private Integer creatorId;

    // Getters and setters
    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public List<Integer> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Integer> memberIds) {
        this.memberIds = memberIds;
    }

    public List<String> getMemberUsernames() {
        return memberUsernames;
    }

    public void setMemberUsernames(List<String> memberUsernames) {
        this.memberUsernames = memberUsernames;
    }

    public List<String> getMemberEmails() {
        return memberEmails;
    }

    public void setMemberEmails(List<String> memberEmails) {
        this.memberEmails = memberEmails;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Integer creatorId) {
        this.creatorId = creatorId;
    }

    public List<String> getExternalEmails() {
        return externalEmails;
    }

    public void setExternalEmails(List<String> externalEmails) {
        this.externalEmails = externalEmails;
    }
}