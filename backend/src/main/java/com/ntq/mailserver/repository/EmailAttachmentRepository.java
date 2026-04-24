package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.EmailAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailAttachmentRepository extends JpaRepository<EmailAttachment, Integer> {
    List<EmailAttachment> findByEmailEmailId(Integer emailId);
}
