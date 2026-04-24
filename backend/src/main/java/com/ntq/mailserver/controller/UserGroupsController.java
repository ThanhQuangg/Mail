package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.UserGroupsDTO;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.UserGroupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-groups")
public class UserGroupsController {

    private final UserGroupService userGroupsService;
    private final UserRepository userRepository;

    @Autowired
    public UserGroupsController(UserGroupService userGroupsService, UserRepository userRepository) {
        this.userGroupsService = userGroupsService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<UserGroupsDTO> createUserGroup(@Valid @RequestBody UserGroupsDTO userGroupsDTO) {
        System.out.println("Controller - Received payload: " + userGroupsDTO);
        try {
            Integer creatorId = getCurrentUserId();
            System.out.println("Controller - Creator ID from token: " + creatorId);
            userGroupsDTO.setCreatorId(creatorId);
            System.out.println("Controller - Payload after setting creatorId: " + userGroupsDTO);
            UserGroupsDTO result = userGroupsService.createUserGroup(userGroupsDTO);
            System.out.println("Controller - Group created successfully: " + result);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.out.println("Controller - Error creating group: " + e.getMessage());
            throw e;
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserGroupsDTO> updateUserGroup(@Valid @PathVariable Integer id, @RequestBody UserGroupsDTO userGroupsDTO) {
        System.out.println("Controller - Updating group ID: " + id + ", Payload: " + userGroupsDTO);
        try {
            Integer creatorId = getCurrentUserId();
            System.out.println("Controller - Creator ID from token: " + creatorId);
            userGroupsDTO.setCreatorId(creatorId);
            userGroupsDTO.setGroupId(id);
            UserGroupsDTO result = userGroupsService.updateUserGroup(userGroupsDTO);
            System.out.println("Controller - Group updated successfully: " + result);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.out.println("Controller - Error updating group: " + e.getMessage());
            throw e;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserGroupsDTO> getUserGroupById(@PathVariable Integer id) {
        System.out.println("Controller - Fetching group ID: " + id);
        UserGroupsDTO result = userGroupsService.getUserGroupById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<List<UserGroupsDTO>> getAllUserGroups() {
        System.out.println("Controller - Fetching all groups");
        List<UserGroupsDTO> result = userGroupsService.getAllUserGroups();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/me")
    public ResponseEntity<List<UserGroupsDTO>> getMyUserGroups() {
        System.out.println("Controller - Fetching groups for current user");
        try {
            Integer currentUserId = getCurrentUserId();
            System.out.println("Controller - Current user ID: " + currentUserId);
            List<UserGroupsDTO> userGroups = userGroupsService.getUserGroupsByCreatorId(currentUserId);
            return ResponseEntity.ok(userGroups);
        } catch (Exception e) {
            System.out.println("Controller - Error fetching user groups: " + e.getMessage());
            throw e;
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserGroup(@PathVariable Integer id) {
        System.out.println("Controller - Deleting group ID: " + id);
        userGroupsService.deleteUserGroup(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/creator/{creatorId}")
    public ResponseEntity<List<UserGroupsDTO>> getUserGroupsByCreatorId(@PathVariable Integer creatorId) {
        System.out.println("Controller - Fetching groups for creator ID: " + creatorId);
        List<UserGroupsDTO> userGroups = userGroupsService.getUserGroupsByCreatorId(creatorId);
        return ResponseEntity.ok(userGroups);
    }

    private Integer getCurrentUserId() {
        System.out.println("Controller - Getting current user ID");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            System.out.println("Controller - User not authenticated");
            throw new RuntimeException("User not authenticated");
        }

        // ✅ Principal là refId (String), không phải UserDetails
        String refId = (String) authentication.getPrincipal();
        System.out.println("Controller - refId from token: " + refId);

        // ✅ Tìm user theo refId
        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> {
                    System.out.println("Controller - User not found with refId: " + refId);
                    return new RuntimeException("User not found with refId: " + refId);
                });

        Integer userId = user.getUserId();
        System.out.println("Controller - User ID retrieved: " + userId);

        return userId;
    }
}