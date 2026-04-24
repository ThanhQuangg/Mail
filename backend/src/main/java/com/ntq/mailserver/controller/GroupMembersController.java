package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.GroupMembersDTO;
import com.ntq.mailserver.service.GroupMemberService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/group-members")
public class GroupMembersController {

    private final GroupMemberService groupMembersService;

    @Autowired
    public GroupMembersController(GroupMemberService groupMembersService) {
        this.groupMembersService = groupMembersService;
    }

    @PostMapping
    public ResponseEntity<GroupMembersDTO> addGroupMember(@Valid @RequestBody GroupMembersDTO groupMembersDTO) {
        GroupMembersDTO result = groupMembersService.addGroupMember(groupMembersDTO);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeGroupMember(@PathVariable Integer id) {
        groupMembersService.removeGroupMember(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<GroupMembersDTO>> getMembersByGroupId(@PathVariable Integer groupId) {
        List<GroupMembersDTO> members = groupMembersService.getMembersByGroupId(groupId);
        return ResponseEntity.ok(members);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<GroupMembersDTO>> getGroupsByUserId(@PathVariable Integer userId) {
        List<GroupMembersDTO> groups = groupMembersService.getGroupsByUserId(userId);
        return ResponseEntity.ok(groups);
    }
}
