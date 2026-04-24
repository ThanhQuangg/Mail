package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.GroupMembers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupMembersRepository extends JpaRepository<GroupMembers, Integer> {
    // Tìm tất cả thành viên của một nhóm
    List<GroupMembers> findByGroupGroupId(Integer groupId);

    // Tìm tất cả nhóm của một người dùng
    List<GroupMembers> findByUserUserId(Integer userId);

    // Kiểm tra xem người dùng đã ở trong nhóm chưa
    boolean existsByGroupGroupIdAndUserUserId(Integer groupId, Integer userId);
}