package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.Emails;
import com.ntq.mailserver.enums.Folder;
import com.ntq.mailserver.enums.RecipientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

public interface EmailRepository extends JpaRepository<Emails, Integer> {

    // ================= SENT / DRAFTS / IMPORTANT (dựa vào userId) =================
    @Query("SELECT e FROM Emails e " +
            "WHERE e.sender.userId = :userId AND e.folder = :folder " +
            "ORDER BY COALESCE(e.sentAt, e.createdAt) DESC")
    Page<Emails> findBySender_UserIdAndFolder(
            @Param("userId") Integer userId,
            @Param("folder") Folder folder,
            Pageable pageable
    );

    // ================= SENT / DRAFTS / IMPORTANT (dựa vào refId) =================
    @Query("SELECT e FROM Emails e " +
            "WHERE e.sender.refId = :refId AND e.folder = :folder " +
            "ORDER BY COALESCE(e.sentAt, e.createdAt) DESC")
    Page<Emails> findBySender_RefIdAndFolder(
            @Param("refId") String refId,
            @Param("folder") Folder folder,
            Pageable pageable
    );

    // ================= COUNT SENT/DRAFTS/IMPORTANT (dựa vào userId) =================
    long countBySender_UserIdAndFolder(Integer senderUserId, Folder folder);

    // ================= COUNT SENT/DRAFTS/IMPORTANT (dựa vào refId) =================
    @Query("SELECT COUNT(e) FROM Emails e " +
            "WHERE e.sender.refId = :refId AND e.folder = :folder")
    long countBySender_RefIdAndFolder(
            @Param("refId") String refId,
            @Param("folder") Folder folder
    );

    // ================= INBOX / SPAM / TRASH (dựa vào recipient status) =================
    @Query("SELECT e FROM Emails e JOIN e.recipients r " +
            "WHERE r.recipientEmail = :email AND r.status = :status " +
            "ORDER BY COALESCE(e.sentAt, e.createdAt) DESC")
    Page<Emails> findByRecipients_StatusAndRecipientEmail(
            @Param("status") RecipientStatus status,
            @Param("email") String email,
            Pageable pageable
    );

    // ================= COUNT INBOX / SPAM / TRASH =================
    @Query("SELECT COUNT(DISTINCT e) FROM Emails e JOIN e.recipients r " +
            "WHERE r.status = :status AND r.recipientEmail = :email")
    long countByRecipients_StatusAndRecipientEmail(
            @Param("status") RecipientStatus status,
            @Param("email") String recipientEmail
    );

    // ================= FIND BY EMAIL (dùng cho folder SENT/DRAFTS) =================
    @Query("SELECT e FROM Emails e " +
            "WHERE e.folder = :folder AND e.sender.email = :email " +
            "ORDER BY COALESCE(e.sentAt, e.createdAt) DESC")
    Page<Emails> findByFolderAndSender_Email(
            @Param("folder") Folder folder,
            @Param("email") String email,
            Pageable pageable
    );

    // ================= OTHER QUERIES =================
    @Query("SELECT e FROM Emails e WHERE e.sender.userId = :userId")
    List<Emails> findBySender_UserId(@Param("userId") Integer userId);

    @Query("SELECT e FROM Emails e JOIN e.recipients r WHERE r.recipientEmail = :email")
    List<Emails> findByRecipients_RecipientEmail(@Param("email") String email);

    @Query("SELECT e FROM Emails e " +
            "WHERE e.scheduledAt IS NOT NULL AND e.scheduledAt <= :currentTime " +
            "AND e.sentAt IS NULL AND e.folder = :folder")
    List<Emails> findScheduledEmails(
            @Param("currentTime") ZonedDateTime currentTime,
            @Param("folder") Folder folder
    );

    @Query("SELECT COUNT(e) FROM Emails e JOIN e.recipients r " +
            "WHERE r.status = :status AND r.recipientEmail = :email AND e.isRead = FALSE")
    Long countUnreadEmailsByStatusAndRecipientEmail(
            @Param("status") RecipientStatus status,
            @Param("email") String email
    );

    Optional<Emails> findByMessageId(String messageId);

    @Query("SELECT COUNT(e) > 0 FROM Emails e WHERE e.messageId = :messageId")
    boolean existsByMessageId(@Param("messageId") String messageId);

    @Query("""
                SELECT COUNT(DISTINCT e)
                FROM Emails e
                LEFT JOIN e.recipients r
                WHERE 
                  (e.sender.refId = :refId AND e.folder = 'IMPORTANT')
                  OR
                  (r.recipientEmail = :email AND r.status = 'IMPORTANT')
            """)
    long countImportantCombined(
            @Param("refId") String refId,
            @Param("email") String email
    );

}