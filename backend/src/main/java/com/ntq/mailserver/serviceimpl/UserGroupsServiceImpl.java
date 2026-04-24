package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.UserGroupsDTO;
import com.ntq.mailserver.entity.GroupMembers;
import com.ntq.mailserver.entity.UserGroups;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.GroupMembersRepository;
import com.ntq.mailserver.repository.UserGroupRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.UserGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserGroupsServiceImpl implements UserGroupService {

    private final UserGroupRepository userGroupsRepository;
    private final GroupMembersRepository groupMembersRepository;
    private final UserRepository userRepository;

    @Autowired
    public UserGroupsServiceImpl(UserGroupRepository userGroupsRepository,
                                 GroupMembersRepository groupMembersRepository,
                                 UserRepository userRepository) {
        this.userGroupsRepository = userGroupsRepository;
        this.groupMembersRepository = groupMembersRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserGroupsDTO createUserGroup(UserGroupsDTO userGroupsDTO) {
        System.out.println("Service - Creating group with DTO: " + userGroupsDTO);
        if (userGroupsRepository.findByGroupName(userGroupsDTO.getGroupName()).isPresent()) {
            System.out.println("Service - Group name already exists: " + userGroupsDTO.getGroupName());
            throw new RuntimeException("Group name already exists: " + userGroupsDTO.getGroupName());
        }

        // Kiểm tra creatorId hợp lệ
        Integer creatorId = userGroupsDTO.getCreatorId();
        System.out.println("Service - Creator ID from DTO: " + creatorId);
        if (creatorId == null) {
            System.out.println("Service - Creator ID is null");
            throw new RuntimeException("Creator ID cannot be null");
        }
        Users creator = userRepository.findById(creatorId)
                .orElseThrow(() -> {
                    System.out.println("Service - User not found with ID: " + creatorId);
                    return new RuntimeException("User not found with ID: " + creatorId);
                });
        System.out.println("Service - Creator found: " + creator.getUsername());

        UserGroups userGroup = new UserGroups();
        userGroup.setGroupName(userGroupsDTO.getGroupName());
        userGroup.setCreatorId(creatorId);
        userGroup.setCreatedAt(LocalDateTime.now());
        System.out.println("Service - UserGroup before save: groupName=" + userGroup.getGroupName() + ", creatorId=" + userGroup.getCreatorId());

        try {
            userGroup = userGroupsRepository.save(userGroup);
            System.out.println("Service - UserGroup saved: groupId=" + userGroup.getGroupId());
        } catch (Exception e) {
            System.out.println("Service - Error saving UserGroup: " + e.getMessage());
            throw e;
        }

        List<GroupMembers> members = new ArrayList<>();
        // Thêm thành viên trong hệ thống
        if (userGroupsDTO.getMemberIds() != null) {
            for (Integer userId : userGroupsDTO.getMemberIds()) {
                Users user = userRepository.findById(userId)
                        .orElseThrow(() -> {
                            System.out.println("Service - User not found with ID: " + userId);
                            return new RuntimeException("User not found with ID: " + userId);
                        });
                GroupMembers groupMember = new GroupMembers();
                groupMember.setGroup(userGroup);
                groupMember.setUser(user);
                members.add(groupMember);
                System.out.println("Service - Added member: userId=" + userId);
            }
        }
        // Thêm email bên ngoài
        if (userGroupsDTO.getExternalEmails() != null) {
            for (String email : userGroupsDTO.getExternalEmails()) {
                if (!isValidEmail(email)) {
                    System.out.println("Service - Invalid email format: " + email);
                    throw new RuntimeException("Invalid email format: " + email);
                }
                GroupMembers groupMember = new GroupMembers();
                groupMember.setGroup(userGroup);
                groupMember.setExternalEmail(email);
                members.add(groupMember);
                System.out.println("Service - Added external email: " + email);
            }
        }
        userGroup.setMembers(members);

        try {
            userGroup = userGroupsRepository.save(userGroup);
            System.out.println("Service - UserGroup with members saved: groupId=" + userGroup.getGroupId());
        } catch (Exception e) {
            System.out.println("Service - Error saving UserGroup with members: " + e.getMessage());
            throw e;
        }

        UserGroupsDTO result = mapToDTO(userGroup);
        System.out.println("Service - Returning DTO: " + result);
        return result;
    }

    @Override
    @Transactional
    public UserGroupsDTO updateUserGroup(UserGroupsDTO userGroupsDTO) {
        System.out.println("Service - Updating group with DTO: " + userGroupsDTO);
        UserGroups userGroup = userGroupsRepository.findById(userGroupsDTO.getGroupId())
                .orElseThrow(() -> {
                    System.out.println("Service - Group not found with ID: " + userGroupsDTO.getGroupId());
                    return new RuntimeException("Group not found with ID: " + userGroupsDTO.getGroupId());
                });

        if (!userGroup.getGroupName().equals(userGroupsDTO.getGroupName()) &&
                userGroupsRepository.findByGroupName(userGroupsDTO.getGroupName()).isPresent()) {
            System.out.println("Service - Group name already exists: " + userGroupsDTO.getGroupName());
            throw new RuntimeException("Group name already exists: " + userGroupsDTO.getGroupName());
        }

        Integer creatorId = userGroupsDTO.getCreatorId();
        System.out.println("Service - Creator ID from DTO: " + creatorId);
        if (creatorId == null) {
            System.out.println("Service - Creator ID is null");
            throw new RuntimeException("Creator ID cannot be null");
        }
        userRepository.findById(creatorId)
                .orElseThrow(() -> {
                    System.out.println("Service - User not found with ID: " + creatorId);
                    return new RuntimeException("User not found with ID: " + creatorId);
                });

        userGroup.setGroupName(userGroupsDTO.getGroupName());
        userGroup.setCreatorId(creatorId);

        groupMembersRepository.deleteAll(userGroup.getMembers());
        userGroup.getMembers().clear();

        List<GroupMembers> members = new ArrayList<>();
        if (userGroupsDTO.getMemberIds() != null) {
            for (Integer userId : userGroupsDTO.getMemberIds()) {
                Users user = userRepository.findById(userId)
                        .orElseThrow(() -> {
                            System.out.println("Service - User not found with ID: " + userId);
                            return new RuntimeException("User not found with ID: " + userId);
                        });
                GroupMembers groupMember = new GroupMembers();
                groupMember.setGroup(userGroup);
                groupMember.setUser(user);
                members.add(groupMember);
                System.out.println("Service - Added member: userId=" + userId);
            }
        }
        if (userGroupsDTO.getExternalEmails() != null) {
            for (String email : userGroupsDTO.getExternalEmails()) {
                if (!isValidEmail(email)) {
                    System.out.println("Service - Invalid email format: " + email);
                    throw new RuntimeException("Invalid email format: " + email);
                }
                GroupMembers groupMember = new GroupMembers();
                groupMember.setGroup(userGroup);
                groupMember.setExternalEmail(email);
                members.add(groupMember);
                System.out.println("Service - Added external email: " + email);
            }
        }
        userGroup.setMembers(members);

        try {
            userGroup = userGroupsRepository.save(userGroup);
            System.out.println("Service - UserGroup updated: groupId=" + userGroup.getGroupId());
        } catch (Exception e) {
            System.out.println("Service - Error updating UserGroup: " + e.getMessage());
            throw e;
        }

        return mapToDTO(userGroup);
    }

    @Override
    @Transactional
    public UserGroupsDTO getUserGroupById(Integer groupId) {
        System.out.println("Service - Fetching group ID: " + groupId);
        UserGroups userGroup = userGroupsRepository.findById(groupId)
                .orElseThrow(() -> {
                    System.out.println("Service - Group not found with ID: " + groupId);
                    return new RuntimeException("Group not found with ID: " + groupId);
                });
        return mapToDTO(userGroup);
    }

    @Override
    @Transactional
    public List<UserGroupsDTO> getAllUserGroups() {
        System.out.println("Service - Fetching all groups");
        return userGroupsRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteUserGroup(Integer groupId) {
        System.out.println("Service - Deleting group ID: " + groupId);
        if (!userGroupsRepository.existsById(groupId)) {
            System.out.println("Service - Group not found with ID: " + groupId);
            throw new RuntimeException("Group not found with ID: " + groupId);
        }
        userGroupsRepository.deleteById(groupId);
    }

    @Override
    @Transactional
    public List<UserGroupsDTO> getUserGroupsByCreatorId(Integer creatorId) {
        System.out.println("Service - Fetching groups for creator ID: " + creatorId);
        userRepository.findById(creatorId)
                .orElseThrow(() -> {
                    System.out.println("Service - User not found with ID: " + creatorId);
                    return new RuntimeException("User not found with ID: " + creatorId);
                });

        List<UserGroups> userGroups = userGroupsRepository.findByCreatorId(creatorId);
        return userGroups.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<String> getEmailsByGroupId(Integer groupId) {
        System.out.println("Service - Fetching emails for group ID: " + groupId);
        userGroupsRepository.findById(groupId)
                .orElseThrow(() -> {
                    System.out.println("Service - Group not found with ID: " + groupId);
                    return new RuntimeException("Group not found with ID: " + groupId);
                });
        return userGroupsRepository.findEmailsByGroupId(groupId);
    }

    private UserGroupsDTO mapToDTO(UserGroups userGroup) {
        UserGroupsDTO dto = new UserGroupsDTO();
        dto.setGroupId(userGroup.getGroupId());
        dto.setGroupName(userGroup.getGroupName());
        dto.setCreatorId(userGroup.getCreatorId());
        dto.setCreatedAt(userGroup.getCreatedAt());
        if (userGroup.getMembers() != null) {
            dto.setMemberIds(userGroup.getMembers().stream()
                    .filter(gm -> gm.getUser() != null)
                    .map(gm -> gm.getUser().getUserId())
                    .collect(Collectors.toList()));
            dto.setMemberUsernames(userGroup.getMembers().stream()
                    .filter(gm -> gm.getUser() != null)
                    .map(gm -> gm.getUser().getUsername())
                    .collect(Collectors.toList()));
            dto.setMemberEmails(userGroup.getMembers().stream()
                    .filter(gm -> gm.getUser() != null && gm.getUser().getEmail() != null && !gm.getUser().getEmail().isEmpty())
                    .map(gm -> gm.getUser().getEmail())
                    .collect(Collectors.toList()));
            dto.setExternalEmails(userGroup.getMembers().stream()
                    .filter(gm -> gm.getExternalEmail() != null)
                    .map(GroupMembers::getExternalEmail)
                    .collect(Collectors.toList()));
        } else {
            dto.setMemberIds(new ArrayList<>());
            dto.setMemberUsernames(new ArrayList<>());
            dto.setMemberEmails(new ArrayList<>());
            dto.setExternalEmails(new ArrayList<>());
        }
        return dto;
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(emailRegex);
    }
}