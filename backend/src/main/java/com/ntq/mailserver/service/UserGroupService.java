package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.UserGroupsDTO;

import java.util.List;

public interface UserGroupService {
    UserGroupsDTO createUserGroup(UserGroupsDTO userGroupsDTO);
    UserGroupsDTO updateUserGroup(UserGroupsDTO userGroupsDTO);
    UserGroupsDTO getUserGroupById(Integer groupId);
    List<UserGroupsDTO> getAllUserGroups();
    void deleteUserGroup(Integer groupId);
    List<UserGroupsDTO> getUserGroupsByCreatorId(Integer creatorId);
    List<String> getEmailsByGroupId(Integer groupId); // Thêm phương thức lấy emails
}