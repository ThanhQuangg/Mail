//package com.ntq.mailserver.service;
//
//import com.ntq.mailserver.dto.EmailsDTO;
//import com.ntq.mailserver.entity.EmailRecipients;
//import com.ntq.mailserver.entity.Emails;
//import com.ntq.mailserver.entity.RecipientTypes;
//import com.ntq.mailserver.entity.Users;
//import com.ntq.mailserver.enums.Folder;
//import com.ntq.mailserver.enums.RecipientStatus;
//import com.ntq.mailserver.repository.EmailRecipientRepository;
//import com.ntq.mailserver.repository.EmailRepository;
//import com.ntq.mailserver.repository.RecipientTypesRepository;
//import com.ntq.mailserver.repository.UserRepository;
//import org.apache.commons.codec.digest.DigestUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Propagation;
//import org.springframework.transaction.annotation.Transactional;
//
//import jakarta.mail.*;
//import jakarta.mail.internet.InternetAddress;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.util.*;
//
//@Service
//public class EmailSyncService {
//    private static final Logger logger = LoggerFactory.getLogger(EmailSyncService.class);
//
//    @Autowired
//    private EmailRepository emailRepository;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private AESEncryptionService aesEncryptionService;
//
//    @Autowired
//    private EmailRecipientRepository emailRecipientsRepository;
//
//    @Autowired
//    private RecipientTypesRepository recipientTypesRepository;
//
//    private String generateFallbackMessageId(Message message) throws MessagingException, IOException {
//        String subject = message.getSubject() != null ? message.getSubject() : "";
//        String sentDate = message.getSentDate() != null ? message.getSentDate().toString() : "";
//        String content = message.getContent() != null ? message.getContent().toString() : "";
//        return DigestUtils.md5Hex(subject + sentDate + content);
//    }
//
////    @Scheduled(fixedRate = 300000)
//    public void syncEmails() {
//        logger.info("🚀 Start syncing emails at {}", LocalDateTime.now());
//
//        List<Users> users = userRepository.findAll();
//        for (Users user : users) {
//            if (user.getSmtpPassword() == null || user.getSmtpPassword().isEmpty()) {
//                logger.info("⏭ Skip user {} vì chưa có smtpPassword", user.getEmail());
//                continue;
//            }
//
//            try {
//                String imapUsername = user.getEmail();
//                String imapPassword = aesEncryptionService.decrypt(user.getSmtpPassword());
//
//                Properties props = new Properties();
//                props.put("mail.store.protocol", "imap");
//                props.put("mail.imap.host", "imap.mailix.vn");
//                props.put("mail.imap.port", "993");
//                props.put("mail.imap.ssl.enable", "true");
//
//                Session session = Session.getInstance(props);
//                Store store = session.getStore("imap");
//                store.connect(imapUsername, imapPassword);
//
//                String[] folders = {"INBOX", "Sent"};
//                for (String folderName : folders) {
//                    jakarta.mail.Folder mailFolder = store.getFolder(folderName);
//                    if (!mailFolder.exists()) {
//                        logger.warn("❌ Folder {} không tồn tại cho user {}", folderName, imapUsername);
//                        continue;
//                    }
//
//                    mailFolder.open(jakarta.mail.Folder.READ_ONLY);
//                    Message[] messages = mailFolder.getMessages();
//                    logger.info("📥 {} emails trong {} của {}", messages.length, folderName, imapUsername);
//
//                    for (Message message : messages) {
//                        try {
//                            processSingleMessage(message, imapUsername, folderName, user);
//                        } catch (Exception ex) {
//                            logger.error("⚠️ Lỗi xử lý message trong {} của user {}: {}", folderName, imapUsername, ex.getMessage(), ex);
//                        }
//                    }
//
//                    mailFolder.close(false);
//                }
//                store.close();
//
//            } catch (Exception e) {
//                logger.error("❌ Sync failed for {}: {}", user.getEmail(), e.getMessage(), e);
//            }
//        }
//        logger.info("🏁 Completed syncing emails");
//    }
//
//    private void processSingleMessage(Message message, String imapUsername, String folderName, Users user) throws Exception {
//        String[] headers = message.getHeader("Message-ID");
//        String messageId = (headers != null && headers.length > 0)
//                ? headers[0]
//                : generateFallbackMessageId(message);
//
//        if (messageId == null || messageId.isEmpty()) {
//            logger.warn("Skipping message with null/empty messageId in folder {}", folderName);
//            return;
//        }
//
//        if (!emailRepository.existsByMessageId(messageId)) {
//            EmailsDTO dto = convertMessageToDTO(message, imapUsername, folderName);
//            if (dto != null) {
//                saveEmailToDatabase(dto, user);
//                logger.info("✅ Saved email {} [{}] in folder {}", messageId, dto.getSubject(), folderName);
//            }
//        } else {
//            logger.debug("Email with messageId {} already exists, skipping", messageId);
//        }
//    }
//
//    private EmailsDTO convertMessageToDTO(Message message, String accountEmail, String folderName)
//            throws MessagingException, IOException {
//        EmailsDTO dto = new EmailsDTO();
//        dto.setSubject(message.getSubject());
//
//        String senderEmail = (message.getFrom() != null && message.getFrom().length > 0)
//                ? ((InternetAddress) message.getFrom()[0]).getAddress()
//                : "unknown@mailix.vn";
//        dto.setSenderEmail(senderEmail);
//
//        if (senderEmail.startsWith("MAILER-DAEMON")) return null;
//
//        List<String> toEmails = new ArrayList<>();
//        if (message.getRecipients(Message.RecipientType.TO) != null) {
//            for (Address addr : message.getRecipients(Message.RecipientType.TO)) {
//                toEmails.add(((InternetAddress) addr).getAddress());
//            }
//        }
//        dto.setToEmails(toEmails);
//
//        dto.setBody(message.getContent() instanceof String ? (String) message.getContent() : "[MIME]");
//        dto.setSentAt(message.getSentDate() != null
//                ? message.getSentDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
//                : LocalDateTime.now());
//        dto.setCreatedAt(LocalDateTime.now());
//        dto.setFolder(folderName);
//
//        String[] msgIds = message.getHeader("Message-ID");
//        dto.setMessageId(msgIds != null && msgIds.length > 0 ? msgIds[0] : null);
//
//        return dto;
//    }
//
//    private String mapFolderToStatus(String folderName) {
//        if ("INBOX".equalsIgnoreCase(folderName)) return "INBOX";
//        if ("Sent".equalsIgnoreCase(folderName)) return "SENT";
//        return "PENDING";
//    }
//
//    private Folder mapFolderToEnum(String folderName) {
//        try {
//            return Folder.valueOf(folderName.toUpperCase());
//        } catch (IllegalArgumentException e) {
//            logger.warn("Invalid folder name: {}. Defaulting to PENDING", folderName);
//            return Folder.PENDING;
//        }
//    }
//
//    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
//    public void saveEmailToDatabase(EmailsDTO emailDTO, Users user) {
//        logger.debug("🟢 [SAVE] Bắt đầu lưu email cho user {} - messageId: {}", user.getEmail(), emailDTO.getMessageId());
//
//        try {
//            // 1️⃣ Kiểm tra trùng messageId
//            if (emailRepository.findByMessageId(emailDTO.getMessageId()).isPresent()) {
//                logger.debug("⚠️ Email với messageId {} đã tồn tại, bỏ qua lưu.", emailDTO.getMessageId());
//                return;
//            }
//
//            // 2️⃣ Tạo mới email
//            Emails email = new Emails();
//            email.setSubject(emailDTO.getSubject());
//            email.setSenderEmail(emailDTO.getSenderEmail());
//            email.setBody(emailDTO.getBody());
//            email.setSentAt(emailDTO.getSentAt());
//            email.setCreatedAt(emailDTO.getCreatedAt());
//            email.setMessageId(emailDTO.getMessageId());
//            email.setFolder(mapFolderToEnum(emailDTO.getFolder()));
//
//            // 3️⃣ Gán sender nếu có
//            if (emailDTO.getSenderEmail() != null && !emailDTO.getSenderEmail().isEmpty()) {
//                userRepository.findByEmail(emailDTO.getSenderEmail()).ifPresentOrElse(
//                        senderUser -> {
//                            email.setSender(senderUser);
//                            logger.debug("📧 Gán senderId={} cho senderEmail={}", senderUser.getUserId(), emailDTO.getSenderEmail());
//                        },
//                        () -> logger.info("⚠️ Không tìm thấy user có email={}, chỉ lưu senderEmail text.", emailDTO.getSenderEmail())
//                );
//            }
//
//            // 4️⃣ Lưu email
//            Emails savedEmail = emailRepository.saveAndFlush(email);
//            logger.debug("💾 Email được lưu với ID={} - messageId={}", savedEmail.getEmailId(), savedEmail.getMessageId());
//
//            // 5️⃣ Xử lý recipient type
//            RecipientTypes recipientType = recipientTypesRepository.findByTypeName("TO")
//                    .orElseGet(() -> {
//                        RecipientTypes newType = new RecipientTypes();
//                        newType.setTypeName("TO");
//                        return recipientTypesRepository.saveAndFlush(newType);
//                    });
//
//            // 6️⃣ Lưu recipient
//            EmailRecipients recipient = new EmailRecipients();
//            recipient.setEmail(savedEmail);
//            recipient.setRecipient(user);
//            recipient.setRecipientEmail(user.getEmail());
//            recipient.setRecipientType(recipientType);
//            recipient.setStatus(RecipientStatus.valueOf(mapFolderToStatus(emailDTO.getFolder())));
//
//            emailRecipientsRepository.saveAndFlush(recipient);
//            logger.info("✅ [DONE] Email {} ánh xạ thành công cho user {} trong folder {}", savedEmail.getMessageId(), user.getEmail(), emailDTO.getFolder());
//
//        } catch (Exception e) {
//            logger.error("❌ [FAIL] Lỗi khi lưu email cho user {} - messageId {}: {}", user.getEmail(), emailDTO.getMessageId(), e.getMessage(), e);
//            throw e;
//        }
//    }
//}
