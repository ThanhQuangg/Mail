package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.EmailRecipients;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailRecipientRepository extends JpaRepository<EmailRecipients, Integer> {
    List<EmailRecipients> findByEmailEmailId(Integer emailId);
    boolean existsByEmailEmailIdAndRecipientUserId(Integer emailId, Integer recipientId);
    boolean existsByEmailEmailIdAndRecipientEmail(Integer emailId, String recipientEmail);
}