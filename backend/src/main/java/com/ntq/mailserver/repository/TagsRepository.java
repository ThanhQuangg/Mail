package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.Tags;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagsRepository extends JpaRepository<Tags, Integer> {
    List<Tags> findByUser_UserId(Integer userId);
    boolean existsByUser_UserIdAndTagName(Integer userId, String tagName);
}