package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.UserGroups;
import com.ntq.mailserver.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserGroupRepository extends JpaRepository<UserGroups, Integer> {
    Optional<UserGroups> findByGroupName(String groupName);

    @Query("SELECT ug FROM UserGroups ug WHERE ug.creatorId = :userId")
    List<UserGroups> findByCreatorId(@Param("userId") Integer userId);

    @Query("SELECT COALESCE(u.email, gm.externalEmail) FROM UserGroups ug JOIN ug.members gm LEFT JOIN gm.user u WHERE ug.groupId = :groupId")
    List<String> findEmailsByGroupId(@Param("groupId") Integer groupId);


}