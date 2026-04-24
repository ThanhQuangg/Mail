package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.GroupMembersDTO;
import java.util.List;

public interface GroupMemberService {

    GroupMembersDTO addGroupMember(GroupMembersDTO groupMembersDTO);

    void removeGroupMember(Integer id);

    List<GroupMembersDTO> getMembersByGroupId(Integer groupId);

    List<GroupMembersDTO> getGroupsByUserId(Integer userId);
}