package com.ntq.mailserver.dto;

public class GroupMembersDTO {
    private Integer id;
    private Integer groupId; // Nhóm liên quan
    private Integer userId; // Người dùng liên quan
    private String groupName; // Tên nhóm
    private String username;  // Tên người dùng


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
