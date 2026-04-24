package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.GroupMembersDTO;
import com.ntq.mailserver.entity.GroupMembers;
import com.ntq.mailserver.entity.UserGroups;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.GroupMembersRepository;
import com.ntq.mailserver.repository.UserGroupRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.GroupMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupMembersServiceImpl implements GroupMemberService {

    private final GroupMembersRepository groupMembersRepository;
    private final UserGroupRepository userGroupsRepository;
    private final UserRepository userRepository;

    @Autowired
    public GroupMembersServiceImpl(GroupMembersRepository groupMembersRepository,
                                   UserGroupRepository userGroupsRepository,
                                   UserRepository userRepository) {
        this.groupMembersRepository = groupMembersRepository;
        this.userGroupsRepository = userGroupsRepository;
        this.userRepository = userRepository;
    }



    @Override
    public GroupMembersDTO addGroupMember(GroupMembersDTO groupMembersDTO) {
        // Kiểm tra xem người dùng và nhóm có tồn tại không
        UserGroups group = userGroupsRepository.findById(groupMembersDTO.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + groupMembersDTO.getGroupId()));
        Users user = userRepository.findById(groupMembersDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + groupMembersDTO.getUserId()));

        // Kiểm tra xem người dùng đã ở trong nhóm chưa
        if (groupMembersRepository.existsByGroupGroupIdAndUserUserId(groupMembersDTO.getGroupId(), groupMembersDTO.getUserId())) {
            throw new RuntimeException("User is already a member of this group");
        }

        // Tạo GroupMembers entity
        GroupMembers groupMember = new GroupMembers();
        groupMember.setGroup(group);
        groupMember.setUser(user);

        // Lưu vào database
        groupMember = groupMembersRepository.save(groupMember);

        // Chuyển thành DTO
        GroupMembersDTO result = new GroupMembersDTO();
        result.setId(groupMember.getId());
        result.setGroupId(groupMember.getGroup().getGroupId());
        result.setUserId(groupMember.getUser().getUserId());
        result.setGroupName(groupMember.getGroup().getGroupName()); // Nếu DTO có groupName
        result.setUsername(groupMember.getUser().getUsername());    // Nếu DTO có username
        return result;
    }

    @Override
    public void removeGroupMember(Integer id) {
        if (!groupMembersRepository.existsById(id)) {
            throw new RuntimeException("Group member not found with ID: " + id);
        }
        groupMembersRepository.deleteById(id);
    }

    @Override
    public List<GroupMembersDTO> getMembersByGroupId(Integer groupId) {
        List<GroupMembers> members = groupMembersRepository.findByGroupGroupId(groupId);
        return members.stream().map(member -> {
            GroupMembersDTO dto = new GroupMembersDTO();
            dto.setId(member.getId());
            dto.setGroupId(member.getGroup().getGroupId());
            dto.setUserId(member.getUser().getUserId());
            dto.setGroupName(member.getGroup().getGroupName()); // Nếu DTO có groupName
            dto.setUsername(member.getUser().getUsername());    // Nếu DTO có username
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<GroupMembersDTO> getGroupsByUserId(Integer userId) {
        List<GroupMembers> groups = groupMembersRepository.findByUserUserId(userId);
        return groups.stream().map(groupMember -> {
            GroupMembersDTO dto = new GroupMembersDTO();
            dto.setId(groupMember.getId());
            dto.setGroupId(groupMember.getGroup().getGroupId());
            dto.setUserId(groupMember.getUser().getUserId());
            dto.setGroupName(groupMember.getGroup().getGroupName()); // Nếu DTO có groupName
            dto.setUsername(groupMember.getUser().getUsername());    // Nếu DTO có username
            return dto;
        }).collect(Collectors.toList());
    }
}
