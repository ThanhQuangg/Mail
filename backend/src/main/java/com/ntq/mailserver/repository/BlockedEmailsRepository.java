package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.BlockedEmails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlockedEmailsRepository extends JpaRepository<BlockedEmails, Integer> {
    // Tìm danh sách email bị chặn theo userId
    List<BlockedEmails> findByUserUserId(Integer userId);

    // Kiểm tra email bị chặn có tồn tại cho user không
    Optional<BlockedEmails> findByUserUserIdAndBlockedEmail(Integer userId, String blockedEmail);

    // Kiểm tra email đã bị chặn bởi user chưa
    boolean existsByUserUserIdAndBlockedEmail(Integer userId, String blockedEmail);
}