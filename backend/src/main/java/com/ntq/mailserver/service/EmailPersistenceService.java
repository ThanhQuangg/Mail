package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailsDTO;
import com.ntq.mailserver.entity.EmailRecipients;
import com.ntq.mailserver.entity.Emails;
import com.ntq.mailserver.entity.RecipientTypes;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.enums.Folder;
import com.ntq.mailserver.enums.RecipientStatus;
import com.ntq.mailserver.repository.EmailRecipientRepository;
import com.ntq.mailserver.repository.EmailRepository;
import com.ntq.mailserver.repository.RecipientTypesRepository;
import com.ntq.mailserver.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;



@Service
public class EmailPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(EmailPersistenceService.class);

    @Autowired
    private EmailRepository emailRepository;

    @Autowired
    private RecipientTypesRepository recipientTypeRepository;

    @Autowired
    private EmailRecipientRepository emailRecipientRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveEmailToDatabase(EmailsDTO emailDTO, Users user) {
        logger.debug("🟢 [SAVE] Bắt đầu lưu email cho user={} - messageId={}", user.getEmail(), emailDTO.getMessageId());

        if (emailDTO.getMessageId() == null || emailDTO.getMessageId().isEmpty()) {
            logger.warn("⚠️ Bỏ qua email vì không có messageId - subject='{}'", emailDTO.getSubject());
            return;
        }

        if (emailRepository.findByMessageId(emailDTO.getMessageId()).isPresent()) {
            logger.debug("⚠️ Email với messageId {} đã tồn tại, bỏ qua.", emailDTO.getMessageId());
            return;
        }

        try {
            Emails email = new Emails();
            email.setSubject(emailDTO.getSubject());
            email.setSenderEmail(emailDTO.getSenderEmail());
            email.setBody(emailDTO.getBody());
            email.setSentAt(emailDTO.getSentAt());
            email.setCreatedAt(emailDTO.getCreatedAt());
            email.setMessageId(emailDTO.getMessageId());
            email.setFolder(mapFolderToEnum(emailDTO.getFolder()));

            userRepository.findByEmail(emailDTO.getSenderEmail()).ifPresent(email::setSender);

            Emails savedEmail = emailRepository.saveAndFlush(email);
            logger.info("💾 [OK] Lưu email thành công: emailId={} messageId={}", savedEmail.getEmailId(), savedEmail.getMessageId());

            RecipientTypes recipientType = recipientTypeRepository.findByTypeName("TO")
                    .orElseThrow(() -> new RuntimeException("RecipientType 'TO' not found"));

            EmailRecipients recipient = new EmailRecipients();
            recipient.setEmail(savedEmail);
            recipient.setRecipient(user);
            recipient.setRecipientEmail(user.getEmail());
            recipient.setRecipientType(recipientType);
            recipient.setStatus(RecipientStatus.valueOf(mapFolderToStatus(emailDTO.getFolder())));

            emailRecipientRepository.saveAndFlush(recipient);
            logger.info("✅ [DONE] Ánh xạ recipient thành công cho email={} user={}", savedEmail.getMessageId(), user.getEmail());

        } catch (Exception e) {
            logger.error("❌ [FAIL] Lỗi khi lưu email user={} messageId={} - {}",
                    user.getEmail(), emailDTO.getMessageId(), e.getMessage(), e);
            throw e;
        }
    }

    private Folder mapFolderToEnum(String folderName) {
        try {
            return Folder.valueOf(folderName.toUpperCase());
        } catch (Exception e) {
            return Folder.INBOX;
        }
    }

        private String mapFolderToStatus(String folderName) {
        switch (folderName.toUpperCase()) {
            case "INBOX": return "INBOX";
            case "SENT": return "SENT";
            case "IMPORTANT": return "IMPORTANT";
            default: return "PENDING";
        }
    }
}
