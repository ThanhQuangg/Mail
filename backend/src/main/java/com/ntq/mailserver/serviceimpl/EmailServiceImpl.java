package com.ntq.mailserver.serviceimpl;

import java.io.InputStream;
import java.io.IOException;
import java.net.URL;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ntq.mailserver.config.AESUtil;
import com.ntq.mailserver.dto.*;
import com.ntq.mailserver.entity.*;
import com.ntq.mailserver.enums.Folder;
import com.ntq.mailserver.enums.RecipientStatus;
import com.ntq.mailserver.repository.*;
import com.ntq.mailserver.service.*;
import jakarta.activation.DataHandler;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import jakarta.mail.search.ComparisonTerm;
import jakarta.mail.search.ReceivedDateTerm;
import jakarta.mail.util.ByteArrayDataSource;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.codec.digest.DigestUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import jakarta.mail.search.SearchTerm;
import jakarta.mail.search.ReceivedDateTerm;
import jakarta.mail.search.ComparisonTerm;
import java.time.ZoneId;
import java.util.Date;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional
@EnableScheduling
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);


    @Autowired
    private EmailRepository emailsRepository;

    @Autowired
    private UserRepository usersRepository;

    @Autowired
    private EmailAliasesRepository emailAliasesRepository;



    @Autowired
    private EmailAttachmentRepository emailAttachmentRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private AESUtil aesUtil;



    @Autowired
    private EmailPersistenceService emailPersistenceService;

    @Autowired
    private EmailRecipientService emailRecipientService;

    @Autowired
    private EmailRecipientRepository emailRecipientRepository;

    @Autowired
    private StorageUsageService storageUsageService;

    @Autowired
    private EmailSignatureService emailSignatureService;

    @Autowired
    private GroupMembersRepository groupMembersRepository;

    @Autowired
    private AESEncryptionService aesEncryptionService;

    @Autowired
    private EmailRecipientRepository emailRecipientsRepository;

    @Autowired
    private RecipientTypesRepository recipientTypesRepository;

    @Autowired
    private EmailRepository emailRepository;

    private String generateFallbackMessageId(Message message) {
        try {
            String subject = message.getSubject() != null ? message.getSubject() : "NO_SUBJECT";
            String sentDate = message.getSentDate() != null ? message.getSentDate().toString() : "NO_DATE";
            String fallbackId = DigestUtils.sha256Hex(subject + sentDate + UUID.randomUUID());
            logger.debug("🧩 Tạo fallback Message-ID={} cho subject='{}'", fallbackId, subject);
            return fallbackId;
        } catch (Exception e) {
            logger.error("❌ Lỗi khi tạo fallback Message-ID: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public EmailsDTO createEmail(EmailsDTO emailsDTO) {
        Emails email = createEmailEntity(emailsDTO);
        Emails savedEmail = emailsRepository.save(email); // Lưu một lần duy nhất
        return toDTO(savedEmail);
    }

    @Override
    public EmailsDTO updateEmail(Integer emailId, UpdateEmailRequest updateRequest) {
        Emails email = emailsRepository.findById(emailId)
                .orElseThrow(() -> new RuntimeException("Email not found with ID: " + emailId));

        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // ====== Xử lý isDeleted ======
        if (updateRequest.getIsDeleted() != null) {
            if (email.getFolder() == Folder.SENT) {
                email.setDeleted(updateRequest.getIsDeleted());
                email.setFolder(updateRequest.getIsDeleted() ? Folder.TRASH : Folder.SENT);
                email.setDeletedAt(updateRequest.getIsDeleted() ? LocalDateTime.now() : null);
            } else {
                // Người nhận
                email.getRecipients().forEach(recipient -> {
                    if (recipient.getRecipientEmail().equals(currentUserEmail)) {
                        recipient.setDeleted(updateRequest.getIsDeleted());
                        recipient.setStatus(updateRequest.getIsDeleted() ? RecipientStatus.TRASH : RecipientStatus.INBOX);
                        recipient.setDeletedAt(updateRequest.getIsDeleted() ? LocalDateTime.now() : null);
                    }
                });
            }
        }

        // ====== Xử lý isSpam ======
        if (updateRequest.getIsSpam() != null) {
            if (email.getFolder() == Folder.SENT) {
                email.setSpam(updateRequest.getIsSpam());
                if (updateRequest.getIsSpam()) {
                    email.setFolder(Folder.SPAM);
                }
            } else {
                // Người nhận
                email.getRecipients().forEach(recipient -> {
                    if (recipient.getRecipientEmail().equals(currentUserEmail)) {
                        recipient.setSpam(updateRequest.getIsSpam());
                        if (updateRequest.getIsSpam()) {
                            recipient.setStatus(RecipientStatus.SPAM);
                        } else if (!recipient.getDeleted()) {
                            recipient.setStatus(RecipientStatus.INBOX);
                        }
                    }
                });
            }
        }

        // ====== Xử lý isStarred ======
        if (updateRequest.getIsStarred() != null && updateRequest.getIsStarred()) {
            if (email.getFolder() == Folder.SENT) {
                email.setStarred(true);
                email.setFolder(Folder.IMPORTANT);
            } else {
                email.getRecipients().forEach(recipient -> {
                    if (recipient.getStatus() == RecipientStatus.INBOX &&
                            recipient.getRecipientEmail().equals(currentUserEmail)) {
                        recipient.setStarred(true);
                        recipient.setStatus(RecipientStatus.IMPORTANT);
                    }
                });
            }
        }

        Emails updatedEmail = emailsRepository.save(email);
        return toDTO(updatedEmail);
    }


    @Override
    public void deleteEmail(Integer emailId) {
        emailsRepository.deleteById(emailId);
    }

    @Override
    public EmailsDTO getEmailById(Integer emailId) {
        Emails email = emailsRepository.findById(emailId)
                .orElseThrow(() -> new RuntimeException("Email not found with ID: " + emailId));
        return toDTO(email);
    }


    @Override
    public Page<EmailsDTO> getEmailsByUserIdAndFolder(Integer userId, String folder, Pageable pageable) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        String folderUpper = folder == null ? "" : folder.toUpperCase();

        Sort sort = Sort.by(Sort.Direction.DESC, "sentAt", "createdAt");
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        // === SENT, DRAFTS ===
        if (folderUpper.equals("SENT") || folderUpper.equals("DRAFTS")) {
            Folder folderEnum = Folder.valueOf(folderUpper);
            Page<Emails> emailsPage = emailsRepository.findBySender_UserIdAndFolder(userId, folderEnum, sortedPageable);
            return emailsPage.map(this::toDTO);
        }

        // === INBOX, SPAM, TRASH ===
        else if (folderUpper.equals("INBOX") || folderUpper.equals("SPAM") || folderUpper.equals("TRASH")) {
            RecipientStatus statusEnum = RecipientStatus.valueOf(folderUpper);
            Page<Emails> emailsPage = emailsRepository.findByRecipients_StatusAndRecipientEmail(statusEnum, user.getEmail(), sortedPageable);
            return emailsPage.map(this::toDTO);
        }

        // === IMPORTANT ===
        else if (folderUpper.equals("IMPORTANT")) {
            Page<Emails> sentPage = emailsRepository.findBySender_UserIdAndFolder(userId, Folder.IMPORTANT, sortedPageable);
            Page<Emails> receivedPage = emailsRepository.findByRecipients_StatusAndRecipientEmail(RecipientStatus.IMPORTANT, user.getEmail(), sortedPageable);

            List<Emails> allEmails = new ArrayList<>();
            allEmails.addAll(sentPage.getContent());
            allEmails.addAll(receivedPage.getContent());

            allEmails.sort((a, b) -> {
                LocalDateTime aDate = a.getSentAt() != null ? a.getSentAt() : a.getCreatedAt();
                LocalDateTime bDate = b.getSentAt() != null ? b.getSentAt() : b.getCreatedAt();
                return bDate.compareTo(aDate);
            });

            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), allEmails.size());
            List<Emails> pageContent = start > allEmails.size() ? new ArrayList<>() : allEmails.subList(start, end);

            List<EmailsDTO> pageContentDTO = pageContent.stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList());

            long totalSent = emailsRepository.countBySender_UserIdAndFolder(userId, Folder.IMPORTANT);
            long totalReceived = emailsRepository.countByRecipients_StatusAndRecipientEmail(RecipientStatus.IMPORTANT, user.getEmail());
            long totalElements = totalSent + totalReceived;

            return new PageImpl<>(pageContentDTO, pageable, totalElements);
        } else {
            throw new RuntimeException("Unsupported folder: " + folder);
        }
    }

    @Override
    public Page<EmailsDTO> getEmailsByRefIdAndFolder(
            String refId,
            String folder,
            Pageable pageable
    ) {
        Users user = usersRepository.findByRefId(refId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found with refId: " + refId
                        )
                );

        String email = user.getEmail();
        String folderUpper = folder == null ? "" : folder.toUpperCase();

        Sort sort = Sort.by(Sort.Direction.DESC, "sentAt", "createdAt");
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort
        );

        // ===== SENT, DRAFTS =====
        if (folderUpper.equals("SENT") || folderUpper.equals("DRAFTS")) {
            Folder folderEnum = Folder.valueOf(folderUpper);
            return emailsRepository
                    .findBySender_RefIdAndFolder(refId, folderEnum, sortedPageable)
                    .map(this::toDTO);
        }

        // ===== INBOX, SPAM, TRASH =====
        if (folderUpper.equals("INBOX")
                || folderUpper.equals("SPAM")
                || folderUpper.equals("TRASH")) {

            RecipientStatus statusEnum = RecipientStatus.valueOf(folderUpper);
            return emailsRepository
                    .findByRecipients_StatusAndRecipientEmail(
                            statusEnum,
                            email,
                            sortedPageable
                    )
                    .map(this::toDTO);
        }

        // ===== IMPORTANT =====
        if (folderUpper.equals("IMPORTANT")) {
            Page<Emails> sentPage =
                    emailsRepository.findBySender_RefIdAndFolder(
                            refId,
                            Folder.IMPORTANT,
                            sortedPageable
                    );

            Page<Emails> receivedPage =
                    emailsRepository.findByRecipients_StatusAndRecipientEmail(
                            RecipientStatus.IMPORTANT,
                            email,
                            sortedPageable
                    );

            List<Emails> allEmails = new ArrayList<>();
            allEmails.addAll(sentPage.getContent());
            allEmails.addAll(receivedPage.getContent());

            allEmails.sort((a, b) -> {
                LocalDateTime ad = a.getSentAt() != null ? a.getSentAt() : a.getCreatedAt();
                LocalDateTime bd = b.getSentAt() != null ? b.getSentAt() : b.getCreatedAt();
                return bd.compareTo(ad);
            });

            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), allEmails.size());

            List<EmailsDTO> content =
                    start >= allEmails.size()
                            ? List.of()
                            : allEmails.subList(start, end)
                            .stream()
                            .map(this::toDTO)
                            .toList();

            long total =
                    emailsRepository.countBySender_RefIdAndFolder(refId, Folder.IMPORTANT)
                            + emailsRepository.countByRecipients_StatusAndRecipientEmail(
                            RecipientStatus.IMPORTANT,
                            email
                    );

            return new PageImpl<>(content, pageable, total);
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported folder: " + folder
        );
    }


    //Outlook
    // Thêm phương thức mới để lấy email theo email và folder (hỗ trợ đồng bộ với Mail-in-a-Box)
    @Override
    public Page<EmailsDTO> getEmailsByEmailAndFolder(String email, String folder, Pageable pageable) {
        Folder folderEnum;
        try {
            folderEnum = Folder.valueOf(folder.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid folder: " + folder);
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "sentAt", "createdAt");
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        Page<Emails> emailsPage;

        // ----- SENT, DRAFTS, IMPORTANT: kiểm tra folder trong Emails (Enum) -----
        if (folderEnum == Folder.SENT || folderEnum == Folder.DRAFTS || folderEnum == Folder.IMPORTANT) {
            Users user = usersRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
            emailsPage = emailsRepository.findBySender_UserIdAndFolder(user.getUserId(), folderEnum, sortedPageable);

            // ----- INBOX, SPAM, TRASH: kiểm tra status trong EmailRecipients (String) -----
        } else if (folderEnum == Folder.INBOX || folderEnum == Folder.SPAM || folderEnum == Folder.TRASH) {
            RecipientStatus statusEnum;
            try {
                statusEnum = RecipientStatus.valueOf(folderEnum.name());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid recipient status mapping for folder: " + folderEnum);
            }
            emailsPage = emailsRepository.findByRecipients_StatusAndRecipientEmail(statusEnum, email, sortedPageable);

        } else {
            throw new RuntimeException("Unsupported folder: " + folder);
        }

        return emailsPage.map(this::toDTO);
    }


    @Override
    public void sendEmail(Integer emailId) {
        Emails email = emailsRepository.findById(emailId)
                .orElseThrow(() -> new RuntimeException("Email not found with ID: " + emailId));

        String signatureContent = "";
        EmailsDTO emailDTO = toDTO(email);
        if (emailDTO.getSignatureId() != null) {
            EmailSignatureDTO signature = emailSignatureService.getSignatureById(emailDTO.getSignatureId());
            if (signature != null) {
                signatureContent = "<br><br>" + signature.getSignatureContent();
            }
        }

        String originalBody = email.getBody() != null ? email.getBody() : "";
        if (!signatureContent.isEmpty()) {
            email.setBody(originalBody + signatureContent);
        }

        // Kiểm tra senderEmail
        String senderEmail = email.getSenderEmail();
        Users sender = usersRepository.findById(email.getSender().getUserId())
                .orElseThrow(() -> new RuntimeException("Sender not found with ID: " + email.getSender().getUserId()));

        List<EmailRecipientsDTO> recipients = emailRecipientService.getEmailRecipientsByEmailId(emailId);
        if (recipients.isEmpty()) {
            throw new RuntimeException("No recipients found for email ID: " + emailId);
        }

        boolean hasNonAliasRecipients = false;

        try {
            HttpHeaders headers = new HttpHeaders();

            headers.set("Content-Type", "application/json");

            List<String> toList = new ArrayList<>();
            List<String> ccList = new ArrayList<>();
            List<String> bccList = new ArrayList<>();

            for (EmailRecipientsDTO recipient : recipients) {
                String recipientEmail = recipient.getRecipientEmail() != null ? recipient.getRecipientEmail() :
                        (recipient.getRecipientId() != null ? usersRepository.findById(recipient.getRecipientId()).get().getEmail() : null);
                if (recipientEmail == null) {
                    continue;
                }

                Optional<EmailAliases> aliasOptional = emailAliasesRepository.findByAliasEmail(recipientEmail);
                if (aliasOptional.isPresent()) {
                    forwardEmailToPrimary(recipientEmail, senderEmail, email.getSubject(), email.getBody(), email.getEmailId());
                } else {
                    hasNonAliasRecipients = true;
                    switch (recipient.getRecipientType().toUpperCase()) {
                        case "TO":
                            toList.add(recipientEmail);
                            break;
                        case "CC":
                            ccList.add(recipientEmail);
                            break;
                        case "BCC":
                            bccList.add(recipientEmail);
                            break;
                    }
                }
            }

            if (hasNonAliasRecipients) {
                ObjectMapper mapper = new ObjectMapper();
                ObjectNode requestBody = mapper.createObjectNode();

                ObjectNode senderNode = mapper.createObjectNode();
                senderNode.put("email", senderEmail);
                senderNode.put("name", email.getSender().getUsername());
                requestBody.set("sender", senderNode);

                ArrayNode toArray = mapper.createArrayNode();
                for (String toEmail : toList) {
                    ObjectNode emailNode = mapper.createObjectNode();
                    emailNode.put("email", toEmail);
                    toArray.add(emailNode);
                }
                requestBody.set("to", toArray);

                if (!ccList.isEmpty()) {
                    ArrayNode ccArray = mapper.createArrayNode();
                    for (String ccEmail : ccList) {
                        ObjectNode emailNode = mapper.createObjectNode();
                        emailNode.put("email", ccEmail);
                        ccArray.add(emailNode);
                    }
                    requestBody.set("cc", ccArray);
                }

                if (!bccList.isEmpty()) {
                    ArrayNode bccArray = mapper.createArrayNode();
                    for (String bccEmail : bccList) {
                        ObjectNode emailNode = mapper.createObjectNode();
                        emailNode.put("email", bccEmail);
                        bccArray.add(emailNode);
                    }
                    requestBody.set("bcc", bccArray);
                }

                requestBody.put("subject", email.getSubject());

                String htmlContent = email.getBody();
                if (!htmlContent.trim().startsWith("<")) {
                    htmlContent = "<html><body>" + htmlContent.replace("\n", "<br>") + "</body></html>";
                } else {
                    htmlContent = htmlContent.replace("\n", "<br>");
                }

                ArrayNode attachmentArray = mapper.createArrayNode();
                for (EmailAttachment attachment : email.getAttachments()) {
                    ObjectNode attachmentNode = mapper.createObjectNode();
                    attachmentNode.put("name", attachment.getFileName());
                    attachmentNode.put("url", attachment.getFileUrl());
                    if (attachment.getInline() != null && attachment.getInline() && attachment.getCid() != null) {
                        htmlContent = htmlContent.replace("cid:" + attachment.getCid(), attachment.getFileUrl());
                        attachmentArray.add(attachmentNode);
                    } else {
                        attachmentArray.add(attachmentNode);
                    }
                }
                if (!attachmentArray.isEmpty()) {
                    requestBody.set("attachment", attachmentArray);
                }

                requestBody.put("htmlContent", htmlContent);
                requestBody.put("textContent", email.getBody().replaceAll("<[^>]+>", ""));

                String requestBodyJson = mapper.writeValueAsString(requestBody);
                HttpEntity<String> request = new HttpEntity<>(requestBodyJson, headers);



                email.setSentAt(LocalDateTime.now());
                email.setFolder(Folder.SENT);
                emailsRepository.save(email);


            } else {
                email.setSentAt(LocalDateTime.now());
                email.setFolder(Folder.SENT);
                emailsRepository.save(email);

                for (EmailRecipients recipient : emailRecipientRepository.findByEmailEmailId(emailId)) {
                    recipient.setStatus(RecipientStatus.SENT);
                    emailRecipientRepository.save(recipient);
                }
            }
        } catch (Exception e) {
            for (EmailRecipients recipient : emailRecipientRepository.findByEmailEmailId(emailId)) {
                recipient.setStatus(RecipientStatus.FAILED);
                emailRecipientRepository.save(recipient);
            }
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    @Override
    public EmailsDTO sendEmailViaMIAB(EmailsDTO emailsDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String refId = String.valueOf(auth.getName());

        Users sender = usersRepository.findByRefId(refId)
                .orElseThrow(() ->
                        new RuntimeException("Sender not found with refId: " + refId)
                );

        // Giải mã smtpPassword
        String smtpPassword;
        try {
            smtpPassword = aesUtil.decrypt(sender.getSmtpPassword());
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt SMTP password", e);
        }

        // Validate input
        if (emailsDTO.getToEmails() == null || emailsDTO.getToEmails().isEmpty()) {
            throw new IllegalArgumentException("At least one 'To' recipient is required");
        }
        if (emailsDTO.getSubject() == null) {
            emailsDTO.setSubject("");
        }
        if (emailsDTO.getBody() == null) {
            emailsDTO.setBody("");
        }

        // Set folder to DRAFTS initially
        emailsDTO.setFolder(com.ntq.mailserver.enums.Folder.DRAFTS.toString());

        // Create and save email entity
        Emails email = createEmailEntity(emailsDTO);
        Emails savedEmail = emailsRepository.save(email);

        String senderEmail = emailsDTO.getSenderEmail() != null ? emailsDTO.getSenderEmail() : sender.getEmail();
        String senderName = sender.getUsername();

        // Append signature
        String signatureContent = "";
        if (emailsDTO.getSignatureId() != null) {
            EmailSignatureDTO signature = emailSignatureService.getSignatureById(emailsDTO.getSignatureId());
            if (signature != null) {
                signatureContent = "<br><br>" + signature.getSignatureContent();
            }
        }
        String emailBody = emailsDTO.getBody() + signatureContent;

        // SMTP properties
        Properties props = new Properties();
        props.put("mail.smtp.host", "imap.mailix.vn");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(sender.getEmail(), smtpPassword);
            }
        });

        // Lấy danh sách recipient từ DB
        List<EmailRecipients> recipients = emailRecipientRepository.findByEmailEmailId(savedEmail.getEmailId());

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail, senderName));

            // Add recipients
            for (EmailRecipients recipient : recipients) {
                String recipientEmail = recipient.getRecipientEmail();
                if (recipientEmail != null) {
                    switch (recipient.getRecipientType().getTypeName().toUpperCase()) {
                        case "TO":
                            message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
                            break;
                        case "CC":
                            message.addRecipient(Message.RecipientType.CC, new InternetAddress(recipientEmail));
                            break;
                        case "BCC":
                            message.addRecipient(Message.RecipientType.BCC, new InternetAddress(recipientEmail));
                            break;
                    }
                }
            }

            message.setSubject(emailsDTO.getSubject());
            message.setSentDate(new Date());

            // Email content
            String htmlContent = emailBody;
            if (!htmlContent.trim().startsWith("<")) {
                htmlContent = "<html><body>" + htmlContent.replace("\n", "<br>") + "</body></html>";
            }

            // Handle attachments
            if (emailsDTO.getAttachments() != null && !emailsDTO.getAttachments().isEmpty()) {
                MimeBodyPart textPart = new MimeBodyPart();
                textPart.setContent(htmlContent, "text/html; charset=utf-8");

                MimeMultipart multipart = new MimeMultipart();
                multipart.addBodyPart(textPart);

                for (EmailAttachment attachment : savedEmail.getAttachments()) {
                    MimeBodyPart attachmentPart = new MimeBodyPart();

                    // ✅ FIX: Đọc toàn bộ bytes vào memory thay vì dùng openStream() trực tiếp
                    byte[] fileBytes;
                    try (InputStream is = new URL(attachment.getFileUrl()).openStream()) {
                        fileBytes = is.readAllBytes();
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to read attachment: " + attachment.getFileName(), e);
                    }

                    ByteArrayDataSource dataSource = new ByteArrayDataSource(fileBytes,
                            attachment.getFileType() != null ? attachment.getFileType() : "application/octet-stream");
                    attachmentPart.setDataHandler(new DataHandler(dataSource));

                    // ✅ FIX: Encode tên file UTF-8 để hỗ trợ tiếng Việt
                    attachmentPart.setFileName(MimeUtility.encodeText(attachment.getFileName(), "UTF-8", "B"));

                    if (Boolean.TRUE.equals(attachment.getInline()) && attachment.getCid() != null) {
                        attachmentPart.setHeader("Content-ID", "<" + attachment.getCid() + ">");
                        attachmentPart.setDisposition(Part.INLINE);
                        htmlContent = htmlContent.replace("cid:" + attachment.getCid(), attachment.getFileUrl());
                    } else {
                        attachmentPart.setDisposition(Part.ATTACHMENT);
                    }

                    multipart.addBodyPart(attachmentPart);
                }

                message.setContent(multipart);
            } else {
                message.setContent(htmlContent, "text/html; charset=utf-8");
            }

            // Send email
            Transport.send(message);

            // Update status
            savedEmail.setSentAt(LocalDateTime.now());
            savedEmail.setFolder(com.ntq.mailserver.enums.Folder.SENT);
            savedEmail.setMessageId(message.getMessageID());
            emailsRepository.save(savedEmail);

            for (EmailRecipients recipient : recipients) {
                recipient.setStatus(RecipientStatus.INBOX);
                emailRecipientRepository.save(recipient); // ✅ FIX: lưu lại status recipient
            }

            saveToSentFolder(message, senderEmail, smtpPassword);
            return toDTO(savedEmail);

        } catch (Exception e) {
            e.printStackTrace();

            for (EmailRecipients recipient : recipients) {
                recipient.setStatus(RecipientStatus.FAILED);
                emailRecipientRepository.save(recipient);
            }
            throw new RuntimeException("Failed to send email via MIAB: " + e.getMessage(), e);
        }
    }


    @Override
    public Long getUnreadEmailCountByRefId(String refId, String folder) {
        Users user = usersRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("User not found with refId: " + refId));

        return getUnreadEmailCount(user.getUserId(), folder);
    }


    @Override
    public void forwardEmail(Integer emailId, ForwardEmailRequest forwardRequest) {
        // 1. Lấy email gốc
        Emails originalEmail = emailsRepository.findById(emailId)
                .orElseThrow(() -> new RuntimeException("Email not found with ID: " + emailId));
//        String username = SecurityContextHolder.getContext().getAuthentication().getName();
//        Users sender = usersRepository.findByUsername(username)
//                .orElseThrow(() -> new RuntimeException("Sender not found: " + username));
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String refId = String.valueOf(auth.getName());
        Users sender = usersRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("Sender not found with refId: " + refId));

        if (sender == null) {
            throw new RuntimeException("Sender not found for email ID: " + emailId);
        }

        // 2. Giải mã mật khẩu SMTP
        String smtpPassword;
        try {
            smtpPassword = aesUtil.decrypt(sender.getSmtpPassword());
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt SMTP password", e);
        }


        // 4. Lấy signature
        String signatureContent = "";
        if (forwardRequest.getSignatureId() != null) {
            EmailSignatureDTO signature = emailSignatureService.getSignatureById(forwardRequest.getSignatureId());
            if (signature != null) {
                signatureContent = "<br><br>" + signature.getSignatureContent();
            }
        }

        // 5. Xây dựng subject & body forward
        String forwardSubject = "Fwd: " + originalEmail.getSubject();

        ZoneId vietnamZone = ZoneId.of("Asia/Ho_Chi_Minh");
        DateTimeFormatter gmailDateFormatter = DateTimeFormatter
                .ofPattern("EEE, MMM d, yyyy 'at' h:mm a", Locale.ENGLISH)
                .withZone(vietnamZone);

        String sentDate = originalEmail.getSentAt() != null
                ? originalEmail.getSentAt().atZone(vietnamZone).format(gmailDateFormatter)
                : (originalEmail.getCreatedAt() != null
                ? originalEmail.getCreatedAt().atZone(vietnamZone).format(gmailDateFormatter)
                : "Unknown Date");

        // Lấy danh sách TO gốc
        List<EmailRecipients> originalRecipients = emailRecipientRepository.findByEmailEmailId(emailId);
        List<String> originalToEmails = originalRecipients.stream()
                .filter(r -> "TO".equalsIgnoreCase(r.getRecipientType().getTypeName()))
                .map(EmailRecipients::getRecipientEmail)
                .collect(Collectors.toList());

        // Xây dựng body HTML
        StringBuilder forwardBody = new StringBuilder();
        forwardBody.append("<!DOCTYPE html><html><head><meta charset='UTF-8'></head><body style='font-family: Arial, sans-serif; margin: 20px;'>");

        // Thêm tin nhắn bổ sung
        if (forwardRequest.getAdditionalMessage() != null && !forwardRequest.getAdditionalMessage().isEmpty()) {
            String additionalMessage = forwardRequest.getAdditionalMessage()
                    .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    .replace("\n", "<br>");
            forwardBody.append("<div>").append(additionalMessage).append("</div><br>");
        }

        forwardBody.append(signatureContent);

        // Header forward
        forwardBody.append("<div style='border-top: 1px solid #ddd; padding-top: 10px; color: #666; font-style: italic;'>")
                .append("---------- Forwarded message ---------<br>")
                .append("<strong>From:</strong> ").append(htmlEscape(originalEmail.getSenderEmail())).append("<br>")
                .append("<strong>Date:</strong> ").append(sentDate).append("<br>")
                .append("<strong>Subject:</strong> ").append(htmlEscape(originalEmail.getSubject())).append("<br>")
                .append("<strong>To:</strong> ").append(htmlEscape(String.join(", ", originalToEmails))).append("<br>")
                .append("</div><br>");

        // Nội dung email gốc
        String originalBody = originalEmail.getBody() != null ? originalEmail.getBody() : "";
        if (!originalBody.trim().startsWith("<")) {
            originalBody = originalBody.replace("\n", "<br>").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
        forwardBody.append("<div>").append(originalBody).append("</div>");

        // Đóng HTML
        forwardBody.append("</body></html>");

        // 6. Chuẩn bị danh sách người nhận mới
        List<String> toEmails = forwardRequest.getToEmails() != null
                ? forwardRequest.getToEmails().stream()
                .filter(email -> !email.equalsIgnoreCase(sender.getEmail()))
                .collect(Collectors.toList())
                : Collections.emptyList();

        if (toEmails.isEmpty()) {
            throw new RuntimeException("At least one 'To' recipient (other than sender) is required");
        }

        List<String> ccEmails = forwardRequest.getCcEmails() != null
                ? forwardRequest.getCcEmails().stream()
                .filter(email -> !email.equalsIgnoreCase(sender.getEmail()))
                .collect(Collectors.toList())
                : null;

        List<String> bccEmails = forwardRequest.getBccEmails() != null
                ? forwardRequest.getBccEmails().stream()
                .filter(email -> !email.equalsIgnoreCase(sender.getEmail()))
                .collect(Collectors.toList())
                : null;

        // 7. Gửi email qua MIAB
        Properties props = new Properties();
        props.put("mail.smtp.host", "imap.mailix.vn");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(sender.getEmail(), smtpPassword);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(sender.getEmail(), sender.getUsername()));
            message.setSubject(forwardSubject);

            // Thêm người nhận
            for (String to : toEmails) {
                message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            }
            if (ccEmails != null) {
                for (String cc : ccEmails) {
                    message.addRecipient(Message.RecipientType.CC, new InternetAddress(cc));
                }
            }
            if (bccEmails != null) {
                for (String bcc : bccEmails) {
                    message.addRecipient(Message.RecipientType.BCC, new InternetAddress(bcc));
                }
            }

            // Xử lý attachment
            List<EmailAttachment> originalAttachments = originalEmail.getAttachments();
            if (!originalAttachments.isEmpty()) {
                MimeMultipart multipart = new MimeMultipart();

                // Nội dung HTML
                MimeBodyPart htmlPart = new MimeBodyPart();
                String finalHtml = forwardBody.toString();
                for (EmailAttachment att : originalAttachments) {
                    if (Boolean.TRUE.equals(att.getInline()) && att.getCid() != null) {
                        finalHtml = finalHtml.replace("cid:" + att.getCid(), att.getFileUrl());
                    }
                }
                htmlPart.setContent(finalHtml, "text/html; charset=utf-8");
                multipart.addBodyPart(htmlPart);

                // Thêm file đính kèm
                for (EmailAttachment att : originalAttachments) {
                    if (att.getInline() == null || !att.getInline()) {
                        MimeBodyPart attachmentPart = new MimeBodyPart();
                        attachmentPart.setFileName(att.getFileName());
                        attachmentPart.setDataHandler(new DataHandler(new URL(att.getFileUrl()).openStream(), att.getFileType()));
                        multipart.addBodyPart(attachmentPart);
                    } else if (att.getCid() != null) {
                        // Inline image
                        MimeBodyPart inlinePart = new MimeBodyPart();
                        inlinePart.setDataHandler(new DataHandler(new URL(att.getFileUrl()).openStream(), att.getFileType()));
                        inlinePart.setHeader("Content-ID", "<" + att.getCid() + ">");
                        inlinePart.setDisposition(Part.INLINE);
                        multipart.addBodyPart(inlinePart);
                    }
                }

                message.setContent(multipart);
            } else {
                message.setContent(forwardBody.toString(), "text/html; charset=utf-8");
            }

            message.setSentDate(new Date());

            // GỬI EMAIL
            Transport.send(message);


            // 8. Lưu email đã forward vào DB (SENT)
            EmailsDTO forwardedEmailDTO = new EmailsDTO();
            forwardedEmailDTO.setSenderId(sender.getUserId());
            forwardedEmailDTO.setSenderEmail(sender.getEmail());
            forwardedEmailDTO.setSubject(forwardSubject);
            forwardedEmailDTO.setBody(forwardBody.toString());
            forwardedEmailDTO.setFolder("SENT");
            forwardedEmailDTO.setSentAt(LocalDateTime.now());
            forwardedEmailDTO.setCreatedAt(LocalDateTime.now());
            forwardedEmailDTO.setParentEmailId(emailId);
            forwardedEmailDTO.setToEmails(toEmails);
            forwardedEmailDTO.setCcEmails(ccEmails);
            forwardedEmailDTO.setBccEmails(bccEmails);
            forwardedEmailDTO.setSignatureId(forwardRequest.getSignatureId());

            // Copy attachment
            List<EmailAttachmentDTO> attachmentDTOs = originalAttachments.stream().map(att -> {
                EmailAttachmentDTO dto = new EmailAttachmentDTO();
                dto.setFileName(att.getFileName());
                dto.setFileUrl(att.getFileUrl());
                dto.setFileType(att.getFileType());
                dto.setFileSize(att.getFileSize());
                dto.setInline(att.getInline());
                dto.setCid(att.getCid());
                return dto;
            }).collect(Collectors.toList());
            forwardedEmailDTO.setAttachments(attachmentDTOs);

            Emails savedSentEmail = createEmailEntity(forwardedEmailDTO);
            savedSentEmail.setMessageId(message.getMessageID());
            emailsRepository.save(savedSentEmail);

            // THÊM: CẬP NHẬT STATUS NGƯỜI NHẬN → INBOX
            List<EmailRecipients> forwardedRecipients = emailRecipientRepository.findByEmailEmailId(savedSentEmail.getEmailId());
            for (EmailRecipients recipient : forwardedRecipients) {
                recipient.setStatus(RecipientStatus.INBOX);
            }
            emailRecipientRepository.saveAll(forwardedRecipients);

            // Lưu vào Sent folder (nếu cần)
            saveToSentFolder(message, sender.getEmail(), smtpPassword);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to forward email via MIAB: " + e.getMessage(), e);
        }
    }

    // Helper: escape HTML
    private String htmlEscape(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    public Map<String, Long> getEmailCountsByRefId(String refId) {
        // Tìm user theo refId thay vì userId
        Users user = usersRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("User not found with refId: " + refId));

        Map<String, Long> counts = new HashMap<>();
        
        counts.put("sent", emailsRepository.findBySender_RefIdAndFolder(
                refId,
                Folder.SENT,
                Pageable.unpaged()
        ).getTotalElements());

        counts.put("drafts", emailsRepository.findBySender_RefIdAndFolder(
                refId,
                Folder.DRAFTS,
                Pageable.unpaged()
        ).getTotalElements());

        long importantCount = emailsRepository.countImportantCombined(
                refId,
                user.getEmail()
        );
//        counts.put("important", emailsRepository.countBySender_RefIdAndFolder(refId, Folder.IMPORTANT));
        counts.put("important", importantCount);

        // Email mà user nhận → dựa vào bảng recipients (dùng enum RecipientStatus)
        String userEmail = user.getEmail();

        long inboxCount = 0L, spamCount = 0L, trashCount = 0L;

        try {
            RecipientStatus inboxStatus = RecipientStatus.valueOf("INBOX");
            inboxCount = emailsRepository.findByRecipients_StatusAndRecipientEmail(
                    inboxStatus,
                    userEmail,
                    Pageable.unpaged()
            ).getTotalElements();
        } catch (IllegalArgumentException e) {
            System.out.println("RecipientStatus.INBOX not found in enum");
        }

        try {
            RecipientStatus spamStatus = RecipientStatus.valueOf("SPAM");
            spamCount = emailsRepository.findByRecipients_StatusAndRecipientEmail(
                    spamStatus,
                    userEmail,
                    Pageable.unpaged()
            ).getTotalElements();
        } catch (IllegalArgumentException e) {
            System.out.println("RecipientStatus.SPAM not found in enum");
        }

        try {
            RecipientStatus trashStatus = RecipientStatus.valueOf("TRASH");
            trashCount = emailsRepository.findByRecipients_StatusAndRecipientEmail(
                    trashStatus,
                    userEmail,
                    Pageable.unpaged()
            ).getTotalElements();
        } catch (IllegalArgumentException e) {
            System.out.println("RecipientStatus.TRASH not found in enum");
        }

        counts.put("inbox", inboxCount);
        counts.put("spam", spamCount);
        counts.put("trash", trashCount);

        System.out.println("Final counts for refId " + refId + ": " + counts);
        return counts;
    }


    @Override
    public EmailsDTO sendEmailToGroup(Integer groupId, EmailsDTO emailsDTO) {
        if (groupId == null) {
            throw new IllegalArgumentException("Group ID is required");
        }

        List<GroupMembers> groupMembers = groupMembersRepository.findByGroupGroupId(groupId);
        if (groupMembers.isEmpty()) {
            throw new RuntimeException("Group not found or has no members with ID: " + groupId);
        }

        List<String> recipientEmails = new ArrayList<>();
        for (GroupMembers member : groupMembers) {
            Users user = member.getUser();
            if (user != null && user.getEmail() != null && !user.getEmail().isEmpty()) {
                recipientEmails.add(user.getEmail());
            }
            if (member.getExternalEmail() != null && !member.getExternalEmail().isEmpty()) {
                recipientEmails.add(member.getExternalEmail());
            }
        }

        logger.info("📋 Recipients to send: {}", recipientEmails); // kiểm tra có đủ không

        if (recipientEmails.isEmpty()) {
            throw new RuntimeException("No valid recipient emails found for group ID: " + groupId);
        }

        emailsDTO.setToEmails(recipientEmails);

        // ✅ Chỉ tạo email 1 lần
        Emails email = createEmailEntity(emailsDTO);
        email.setFolder(Folder.SENT);
        email.setSentAt(LocalDateTime.now());
        Emails savedEmail = emailsRepository.save(email);

        // ✅ Lấy recipients đã lưu
        List<EmailRecipients> recipients = emailRecipientRepository.findByEmailEmailId(savedEmail.getEmailId());
        logger.info("📋 Recipients in DB: {}", recipients.stream()
                .map(EmailRecipients::getRecipientEmail)
                .collect(Collectors.toList()));

        // ✅ Lấy SMTP password
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String refId = String.valueOf(auth.getName());
        Users sender = usersRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        String smtpPassword;
        try {
            smtpPassword = aesUtil.decrypt(sender.getSmtpPassword());
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt SMTP password", e);
        }

        // ✅ Gửi SMTP trực tiếp
        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", "imap.mailix.vn");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(sender.getEmail(), smtpPassword);
                }
            });

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(sender.getEmail(), sender.getUsername()));
            message.setSubject(emailsDTO.getSubject());
            message.setSentDate(new Date());

            // ✅ Add tất cả recipients
            for (EmailRecipients recipient : recipients) {
                String recipientEmail = recipient.getRecipientEmail();
                if (recipientEmail != null) {
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
                }
            }

            String htmlContent = emailsDTO.getBody();
            if (!htmlContent.trim().startsWith("<")) {
                htmlContent = "<html><body>" + htmlContent.replace("\n", "<br>") + "</body></html>";
            }
            message.setContent(htmlContent, "text/html; charset=utf-8");

            Transport.send(message);
            logger.info("✅ Email sent to group successfully");

            savedEmail.setMessageId(message.getMessageID());
            emailsRepository.save(savedEmail);

            for (EmailRecipients recipient : recipients) {
                recipient.setStatus(RecipientStatus.INBOX);
                emailRecipientRepository.save(recipient);
            }

            saveToSentFolder(message, sender.getEmail(), smtpPassword);
            return toDTO(savedEmail);

        } catch (Exception e) {
            for (EmailRecipients recipient : recipients) {
                recipient.setStatus(RecipientStatus.FAILED);
                emailRecipientRepository.save(recipient);
            }
            throw new RuntimeException("Failed to send group email: " + e.getMessage(), e);
        }
    }

    @Override
    public EmailsDTO scheduleEmail(EmailsDTO emailsDTO) {
        if (emailsDTO.getScheduledAt() == null) {
            throw new IllegalArgumentException("Thời gian hẹn lịch không được để trống");
        }
        ZonedDateTime nowZoned = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        if (emailsDTO.getScheduledAt().isBefore(nowZoned)) {
            throw new IllegalArgumentException("Thời gian hẹn lịch phải là thời điểm trong tương lai");
        }

        emailsDTO.setFolder(Folder.DRAFTS.toString());
        Emails email = createEmailEntity(emailsDTO);
        email.setScheduledAt(emailsDTO.getScheduledAt());
        Emails savedEmail = emailsRepository.save(email);
        return toDTO(savedEmail);
    }

    @Scheduled(fixedRate = 60000)
    public void processScheduledEmails() {
        ZonedDateTime currentTime = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));

        // Nếu repository findScheduledEmails khai báo param là Folder thì truyền Folder.DRAFTS
        List<Emails> scheduledEmails = emailsRepository.findScheduledEmails(currentTime, Folder.DRAFTS);

        for (Emails email : scheduledEmails) {
            try {
                sendEmail(email.getEmailId());
            } catch (Exception e) {
                System.err.println("Failed to send scheduled email ID " + email.getEmailId() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
    }


    @Override
    public EmailsDTO markEmailAsRead(Integer emailId, Boolean isRead) {
        Emails email = emailsRepository.findById(emailId)
                .orElseThrow(() -> new RuntimeException("Email not found with ID: " + emailId));
        email.setRead(isRead);
        Emails updatedEmail = emailsRepository.save(email);
        return toDTO(updatedEmail);
    }

    @Override
    public Long getUnreadEmailCount(Integer userId, String folder) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        String folderUpper = folder == null ? "" : folder.toUpperCase();

        // Chỉ có các folder dựa trên bảng recipients mới có unread (INBOX, SPAM, TRASH…)
        if (folderUpper.equals("INBOX") || folderUpper.equals("SPAM") || folderUpper.equals("TRASH")) {
            RecipientStatus statusEnum;
            try {
                statusEnum = RecipientStatus.valueOf(folderUpper);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid recipient status: " + folderUpper);
            }
            return emailsRepository.countUnreadEmailsByStatusAndRecipientEmail(statusEnum, user.getEmail());
        }

        // Nếu folder không phải là recipient-based thì trả 0 (hoặc tuỳ bạn muốn khác)
        return 0L;
    }

    public void syncEmails1() {
        logger.info("🚀 Start syncing emails at {}", LocalDateTime.now());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String refId = String.valueOf(auth.getName());

        Users user = usersRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user đang đăng nhập"));

        if (user.getSmtpPassword() == null || user.getSmtpPassword().isEmpty()) {
            logger.info("⏭ Skip user {} vì chưa có smtpPassword", user.getEmail());
            return;
        }

        try {
            String imapUsername = user.getEmail();
            String imapPassword = aesEncryptionService.decrypt(user.getSmtpPassword());

            logger.debug("🔐 Decrypted password for user {}", imapUsername);

            Properties props = new Properties();
            props.put("mail.store.protocol", "imap");
            props.put("mail.imap.host", "imap.mailix.vn");
            props.put("mail.imap.port", "993");
            props.put("mail.imap.ssl.enable", "true");

            Session session = Session.getInstance(props);
            Store store = session.getStore("imap");
            store.connect(imapUsername, imapPassword);
            logger.debug("📡 Connected to IMAP server for user {}", imapUsername);

            jakarta.mail.Folder defaultFolder = store.getDefaultFolder();
            jakarta.mail.Folder[] allFolders = defaultFolder.list("*");

            logger.info("📂 Found {} folders for user {}:", allFolders.length, imapUsername);
            for (jakarta.mail.Folder f : allFolders) {
                logger.info("   ➜ {}", f.getFullName());
            }

            // THÊM: Lấy thời điểm sync lần trước
            LocalDateTime lastSyncedAt = user.getLastSyncedAt();
            Date sinceDate = null;
            if (lastSyncedAt != null) {
                sinceDate = Date.from(lastSyncedAt.atZone(ZoneId.systemDefault()).toInstant());
                logger.info("🕐 Last synced at: {}, will sync emails from this date", lastSyncedAt);
            } else {
                logger.info("🆕 First time sync, will get all emails");
            }

            for (Folder enumFolder : Folder.values()) {
                String expectedFolderName = enumFolder.name();
                jakarta.mail.Folder mailFolder = null;

                for (jakarta.mail.Folder f : allFolders) {
                    if (f.getFullName().equalsIgnoreCase(expectedFolderName) ||
                            f.getFullName().toLowerCase().contains(expectedFolderName.toLowerCase())) {
                        mailFolder = f;
                        break;
                    }
                }

                if (mailFolder == null) {
                    logger.warn("⚠️ Folder '{}' không tồn tại trên server cho user {}", expectedFolderName, imapUsername);
                    continue;
                }

                try {
                    mailFolder.open(jakarta.mail.Folder.READ_ONLY);

                    Message[] messages;

                    // SỬA: Filter email theo thời gian nếu đã có lần sync trước
                    if (sinceDate != null) {
                        // Tìm email có ReceivedDate >= sinceDate
                        SearchTerm newerThan = new ReceivedDateTerm(ComparisonTerm.GE, sinceDate);
                        messages = mailFolder.search(newerThan);
                        logger.info("📥 New emails in '{}' since {}: {}",
                                mailFolder.getFullName(), lastSyncedAt, messages.length);
                    } else {
                        // Lần đầu sync, lấy tất cả
                        messages = mailFolder.getMessages();
                        logger.info("📥 Total emails in '{}' for user {}: {}",
                                mailFolder.getFullName(), imapUsername, messages.length);
                    }

                    for (Message message : messages) {
                        try {
                            String msgId;
                            String[] headers = message.getHeader("Message-ID");
                            if (headers != null && headers.length > 0) {
                                msgId = headers[0];
                            } else {
                                msgId = message.getSubject() + "_" + message.getReceivedDate().getTime();
                            }

                            logger.debug("📩 Message-ID: {}, Received: {}", msgId, message.getReceivedDate());
                            processSingleMessage(message, imapUsername, enumFolder.name(), user);

                        } catch (Exception ex) {
                            logger.error("⚠️ Lỗi xử lý email trong {} của user {}: {}",
                                    enumFolder.name(), imapUsername, ex.getMessage(), ex);
                        }
                    }

                    mailFolder.close(false);
                } catch (Exception ex) {
                    logger.error("❌ Không thể mở folder '{}' của user {}: {}",
                            expectedFolderName, imapUsername, ex.getMessage());
                }
            }

            store.close();
            logger.debug("🔌 Closed IMAP connection for user {}", imapUsername);

            // Cập nhật thời điểm sync
            user.setLastSyncedAt(LocalDateTime.now());
            usersRepository.save(user);

            logger.info("✔ Sync done for {}, next sync from: {}", imapUsername, user.getLastSyncedAt());

        } catch (Exception e) {
            logger.error("❌ Sync failed for user {}. Error: {}", user.getEmail(), e.getMessage(), e);
        }

        logger.info("🏁 Completed syncing emails at {}", LocalDateTime.now());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void processSingleMessage(Message message, String imapUsername, String folderName, Users user) {
        try {
            // 🔹 Gọi đúng hàm convertMessageToDTO (không truyền kiểu dữ liệu vào như trong khai báo)
            EmailsDTO dto = convertMessageToDTO(message, imapUsername, folderName);

            if (dto == null) {
                logger.warn("⚠️ convertMessageToDTO trả về null → bỏ qua email trong folder={} của user={}", folderName, user.getEmail());
                return;
            }

            // 🔹 Kiểm tra messageId hợp lệ
            if (dto.getMessageId() == null || dto.getMessageId().isEmpty() || "null".equalsIgnoreCase(dto.getMessageId())) {
                logger.warn("🚫 Bỏ qua email vì messageId không hợp lệ. subject='{}' from={}", dto.getSubject(), dto.getSenderEmail());
                return;
            }

            // 🔹 Bỏ qua email tự gửi cho chính mình
            if (dto.getSenderEmail() != null && dto.getSenderEmail().equalsIgnoreCase(user.getEmail())) {
                logger.info("🚫 Bỏ qua email tự gửi cho chính mình: {}", dto.getSenderEmail());
                return;
            }

            logger.debug("📩 [PROCESS] Chuẩn bị lưu email subject='{}' user={}", dto.getSubject(), user.getEmail());

            // ✅ Gọi service lưu email (transaction riêng biệt)
            emailPersistenceService.saveEmailToDatabase(dto, user);

        } catch (Exception ex) {
            logger.error("❌ [PROCESS FAIL] folder={} - user={} - error={}", folderName, user.getEmail(), ex.getMessage(), ex);

            // 🔹 Dọn session để tránh lỗi null id hoặc flush lỗi
            try {
                entityManager.clear();
                logger.debug("🧹 Đã reset EntityManager sau lỗi.");
            } catch (Exception e) {
                logger.warn("⚠️ Không thể clear EntityManager: {}", e.getMessage());
            }
        }
    }

    private EmailsDTO convertMessageToDTO(Message message, String accountEmail, String folderName)
            throws MessagingException, IOException {
        EmailsDTO dto = new EmailsDTO();
        dto.setSubject(message.getSubject());

        String senderEmail = (message.getFrom() != null && message.getFrom().length > 0)
                ? ((InternetAddress) message.getFrom()[0]).getAddress()

                : "unknown@mailix.vn";
        dto.setSenderEmail(senderEmail);

        if (senderEmail.startsWith("MAILER-DAEMON")) return null;

        List<String> toEmails = new ArrayList<>();
        if (message.getRecipients(Message.RecipientType.TO) != null) {
            for (Address addr : message.getRecipients(Message.RecipientType.TO)) {
                toEmails.add(((InternetAddress) addr).getAddress());
            }
        }
        dto.setToEmails(toEmails);

        String body = extractTextFromMessage(message);
        dto.setBody(body != null ? body : "[EMPTY]");

        dto.setSentAt(message.getSentDate() != null
                ? message.getSentDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                : LocalDateTime.now());
        dto.setCreatedAt(LocalDateTime.now());
        dto.setFolder(folderName);

        String[] msgIds = message.getHeader("Message-ID");
        dto.setMessageId(msgIds != null && msgIds.length > 0 ? msgIds[0] : null);

        return dto;
    }

    private String extractTextFromMessage(Part part) throws MessagingException, IOException {
        try {
            if (part.isMimeType("text/html")) {
                return (String) part.getContent();
            } else if (part.isMimeType("text/plain")) {
                return (String) part.getContent();
            } else if (part.isMimeType("multipart/*")) {
                Multipart multipart = (Multipart) part.getContent();
                StringBuilder result = new StringBuilder();
                String html = null;
                String text = null;

                for (int i = 0; i < multipart.getCount(); i++) {
                    BodyPart bodyPart = multipart.getBodyPart(i);

                    // ⚠️ Bỏ qua ảnh hoặc file đính kèm
                    String disposition = bodyPart.getDisposition();
                    if (disposition != null && (disposition.equalsIgnoreCase(Part.ATTACHMENT)
                            || disposition.equalsIgnoreCase(Part.INLINE))) {
                        logger.debug("🖼️ Bỏ qua phần đính kèm: {}", bodyPart.getFileName());
                        continue;
                    }

                    String content = extractTextFromMessage(bodyPart);
                    if (bodyPart.isMimeType("text/html")) {
                        html = content;
                    } else if (bodyPart.isMimeType("text/plain")) {
                        text = content;
                    } else {
                        result.append(content != null ? content : "");
                    }
                }

                return html != null ? html : (text != null ? text : result.toString());
            }
        } catch (Exception ex) {
            logger.error("❌ Lỗi khi parse nội dung email: {}", ex.getMessage());
        }

        return "[EMPTY]";
    }

    @Override
    public void forwardEmailToPrimary(String toEmail, String fromEmail, String subject, String body, Integer parentEmailId) {
        Optional<EmailAliases> aliasOptional = emailAliasesRepository.findByAliasEmail(toEmail);
        if (aliasOptional.isPresent()) {
            EmailAliases alias = aliasOptional.get();
            Users user = alias.getUser();
            String primaryEmail = user.getEmail();

            Optional<EmailAliases> primaryAliasCheck = emailAliasesRepository.findByAliasEmail(primaryEmail);
            if (primaryAliasCheck.isPresent()) {
                throw new RuntimeException("Primary email " + primaryEmail + " is also an alias, which is not allowed to prevent infinite forwarding loop.");
            }

            EmailsDTO forwardedEmailDTO = new EmailsDTO();
            forwardedEmailDTO.setSenderId(user.getUserId());
            forwardedEmailDTO.setSenderEmail(fromEmail);
            forwardedEmailDTO.setSubject(subject);
            forwardedEmailDTO.setBody(body);
            forwardedEmailDTO.setFolder(Folder.INBOX.toString());
            forwardedEmailDTO.setCreatedAt(LocalDateTime.now());
            forwardedEmailDTO.setToEmails(Collections.singletonList(primaryEmail));
            forwardedEmailDTO.setParentEmailId(parentEmailId);

            // Sao chép attachments từ email gốc
            if (parentEmailId != null) {
                Emails originalEmail = emailsRepository.findById(parentEmailId).orElse(null);
                if (originalEmail != null) {
                    List<EmailAttachmentDTO> attachmentDTOs = originalEmail.getAttachments().stream().map(attachment -> {
                        EmailAttachmentDTO dto = new EmailAttachmentDTO();
                        dto.setFileName(attachment.getFileName());
                        dto.setFileUrl(attachment.getFileUrl());
                        dto.setFileType(attachment.getFileType());
                        dto.setFileSize(attachment.getFileSize());
                        dto.setInline(attachment.getInline());
                        dto.setCid(attachment.getCid());
                        return dto;
                    }).collect(Collectors.toList());
                    forwardedEmailDTO.setAttachments(attachmentDTOs);
                }
            }

            Emails forwardedEmail = createEmailEntity(forwardedEmailDTO);
            emailsRepository.save(forwardedEmail);

            try {
                HttpHeaders headers = new HttpHeaders();

                headers.set("Content-Type", "application/json");

                ObjectMapper mapper = new ObjectMapper();
                ObjectNode requestBody = mapper.createObjectNode();

                ObjectNode senderNode = mapper.createObjectNode();
                senderNode.put("email", fromEmail);
                senderNode.put("name", usersRepository.findById(user.getUserId())
                        .map(Users::getUsername)
                        .orElse("Unknown Sender"));
                requestBody.set("sender", senderNode);

                ArrayNode toArray = mapper.createArrayNode();
                ObjectNode emailNode = mapper.createObjectNode();
                emailNode.put("email", primaryEmail);
                toArray.add(emailNode);
                requestBody.set("to", toArray);

                requestBody.put("subject", subject);

                String htmlContent = body;
                if (!htmlContent.trim().startsWith("<")) {
                    htmlContent = "<html><body>" + htmlContent.replace("\n", "<br>") + "</body></html>";
                } else {
                    htmlContent = htmlContent.replace("\n", "<br>");
                }

                // Xử lý attachments
                ArrayNode attachmentArray = mapper.createArrayNode();
                if (forwardedEmailDTO.getAttachments() != null) {
                    for (EmailAttachmentDTO attachmentDTO : forwardedEmailDTO.getAttachments()) {
                        ObjectNode attachmentNode = mapper.createObjectNode();
                        attachmentNode.put("name", attachmentDTO.getFileName());
                        attachmentNode.put("url", attachmentDTO.getFileUrl());
                        if (attachmentDTO.getInline() != null && attachmentDTO.getInline() && attachmentDTO.getCid() != null) {
                            htmlContent = htmlContent.replace("cid:" + attachmentDTO.getCid(), attachmentDTO.getFileUrl());
                            attachmentArray.add(attachmentNode);
                        } else {
                            attachmentArray.add(attachmentNode);
                        }
                    }
                }
                if (!attachmentArray.isEmpty()) {
                    requestBody.set("attachment", attachmentArray);
                }

                requestBody.put("htmlContent", htmlContent);
                requestBody.put("textContent", body.replaceAll("<[^>]+>", ""));

                String requestBodyJson = mapper.writeValueAsString(requestBody);
                HttpEntity<String> request = new HttpEntity<>(requestBodyJson, headers);

            } catch (Exception e) {
                for (EmailRecipients recipient : emailRecipientRepository.findByEmailEmailId(forwardedEmail.getEmailId())) {
                    recipient.setStatus(RecipientStatus.FAILED);
                    emailRecipientRepository.save(recipient);
                }
                throw new RuntimeException("Failed to send forwarded email to " + primaryEmail + ": " + e.getMessage(), e);
            }
        } else {
            // Xử lý khi toEmail không phải alias (gửi trực tiếp qua Brevo)
            EmailsDTO directEmailDTO = new EmailsDTO();
            directEmailDTO.setSenderId(usersRepository.findByEmail(fromEmail)
                    .map(Users::getUserId)
                    .orElseThrow(() -> new RuntimeException("Sender not found for email: " + fromEmail)));
            directEmailDTO.setSenderEmail(fromEmail);
            directEmailDTO.setSubject(subject);
            directEmailDTO.setBody(body);
            directEmailDTO.setFolder(Folder.INBOX.toString());
            directEmailDTO.setCreatedAt(LocalDateTime.now());
            directEmailDTO.setToEmails(Collections.singletonList(toEmail));
            directEmailDTO.setParentEmailId(parentEmailId);

            // Sao chép attachments từ email gốc
            if (parentEmailId != null) {
                Emails originalEmail = emailsRepository.findById(parentEmailId).orElse(null);
                if (originalEmail != null) {
                    List<EmailAttachmentDTO> attachmentDTOs = originalEmail.getAttachments().stream().map(attachment -> {
                        EmailAttachmentDTO dto = new EmailAttachmentDTO();
                        dto.setFileName(attachment.getFileName());
                        dto.setFileUrl(attachment.getFileUrl());
                        dto.setFileType(attachment.getFileType());
                        dto.setFileSize(attachment.getFileSize());
                        dto.setInline(attachment.getInline());
                        dto.setCid(attachment.getCid());
                        return dto;
                    }).collect(Collectors.toList());
                    directEmailDTO.setAttachments(attachmentDTOs);
                }
            }

            Emails directEmail = createEmailEntity(directEmailDTO);
            sendEmailToBrevo(directEmail);
        }
    }


    private String getTextFromMimeMultipart(MimeMultipart mimeMultipart) throws MessagingException, IOException {
        StringBuilder result = new StringBuilder();
        int count = mimeMultipart.getCount();
        for (int i = 0; i < count; i++) {
            BodyPart bodyPart = mimeMultipart.getBodyPart(i);
            if (bodyPart.isMimeType("text/plain")) {
                result.append(bodyPart.getContent());
                break;
            } else if (bodyPart.isMimeType("text/html")) {
                result.append(bodyPart.getContent());
            } else if (bodyPart.getContent() instanceof MimeMultipart) {
                result.append(getTextFromMimeMultipart((MimeMultipart) bodyPart.getContent()));
            }
        }
        return result.toString();
    }

    private Emails createEmailEntity(EmailsDTO emailsDTO) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String refId = String.valueOf(auth.getName());

        Users sender = usersRepository.findByRefId(refId)
                .orElseThrow(() ->
                        new RuntimeException("Sender not found with refId: " + refId)
                );

        Emails email = new Emails();
        email.setSender(sender);

        String senderEmail = emailsDTO.getSenderEmail();
        if (senderEmail == null || senderEmail.isEmpty()) {
            senderEmail = sender.getEmail();
            if (senderEmail == null || senderEmail.isEmpty()) {
                throw new RuntimeException("Sender email cannot be null or empty for sender ID: " + emailsDTO.getSenderId());
            }
        }
        email.setSenderEmail(senderEmail);

        email.setSubject(emailsDTO.getSubject());
        email.setBody(emailsDTO.getBody());
        email.setStarred(emailsDTO.getIsStarred() != null ? emailsDTO.getIsStarred() : false);
        email.setDeleted(emailsDTO.getIsDeleted() != null ? emailsDTO.getIsDeleted() : false);
        email.setSpam(emailsDTO.getIsSpam() != null ? emailsDTO.getIsSpam() : false);
        email.setFolder(Folder.valueOf(emailsDTO.getFolder().toUpperCase()));

        if (emailsDTO.getParentEmailId() != null) {
            email.setParentEmail(new Emails());
            email.getParentEmail().setEmailId(emailsDTO.getParentEmailId());
        }
        email.setCreatedAt(emailsDTO.getCreatedAt() != null ? emailsDTO.getCreatedAt() : LocalDateTime.now());
        email.setSentAt(emailsDTO.getSentAt());
        email.setScheduledAt(emailsDTO.getScheduledAt());

        // Xử lý attachments trước khi lưu
        if (emailsDTO.getAttachments() != null && !emailsDTO.getAttachments().isEmpty()) {
            List<EmailAttachment> attachments = email.getAttachments(); // Sử dụng collection hiện tại
            for (EmailAttachmentDTO attachmentDTO : emailsDTO.getAttachments()) {
                EmailAttachment attachment = new EmailAttachment();
                attachment.setEmail(email);
                attachment.setFileName(attachmentDTO.getFileName());
                attachment.setFileUrl(attachmentDTO.getFileUrl());
                attachment.setFileType(attachmentDTO.getFileType());
                attachment.setFileSize(attachmentDTO.getFileSize());
                attachment.setInline(attachmentDTO.getInline());
                attachment.setCid(attachmentDTO.getCid());
                attachments.add(attachment); // Thêm vào collection hiện tại
            }
        }

        Emails savedEmail = emailsRepository.save(email); // Lưu một lần duy nhất

        StorageUsageDTO storageUsageDTO = storageUsageService.getStorageUsageByUserId(email.getSender().getUserId());
        storageUsageDTO.setUsedStorage(storageUsageDTO.getUsedStorage() + calculateEmailSize(email));
        storageUsageDTO.setEmailCount(storageUsageDTO.getEmailCount() + 1);
        storageUsageService.updateStorageUsage(storageUsageDTO);

        if (emailsDTO.getToEmails() != null && !emailsDTO.getToEmails().isEmpty()) {
            for (String recipientEmail : emailsDTO.getToEmails()) {
                EmailRecipientsDTO recipientDTO = new EmailRecipientsDTO();
                recipientDTO.setEmailId(savedEmail.getEmailId());
                recipientDTO.setRecipientEmail(recipientEmail);
                recipientDTO.setRecipientType("TO");
                emailRecipientService.createEmailRecipient(recipientDTO);
            }
        }

        if (emailsDTO.getCcEmails() != null && !emailsDTO.getCcEmails().isEmpty()) {
            for (String recipientEmail : emailsDTO.getCcEmails()) {
                EmailRecipientsDTO recipientDTO = new EmailRecipientsDTO();
                recipientDTO.setEmailId(savedEmail.getEmailId());
                recipientDTO.setRecipientEmail(recipientEmail);
                recipientDTO.setRecipientType("CC");
                emailRecipientService.createEmailRecipient(recipientDTO);
            }
        }

        if (emailsDTO.getBccEmails() != null && !emailsDTO.getBccEmails().isEmpty()) {
            for (String recipientEmail : emailsDTO.getBccEmails()) {
                EmailRecipientsDTO recipientDTO = new EmailRecipientsDTO();
                recipientDTO.setEmailId(savedEmail.getEmailId());
                recipientDTO.setRecipientEmail(recipientEmail);
                recipientDTO.setRecipientType("BCC");
                emailRecipientService.createEmailRecipient(recipientDTO);
            }
        }

        return savedEmail;
    }

    private void sendEmailToBrevo(Emails email) {
        String senderEmail = email.getSenderEmail();
        Users sender = email.getSender();

        List<EmailRecipientsDTO> recipients = emailRecipientService.getEmailRecipientsByEmailId(email.getEmailId());
        if (recipients.isEmpty()) {
            throw new RuntimeException("No recipients found for email ID: " + email.getEmailId());
        }

        try {
            HttpHeaders headers = new HttpHeaders();

            headers.set("Content-Type", "application/json");

            List<String> toList = new ArrayList<>();
            List<String> ccList = new ArrayList<>();
            List<String> bccList = new ArrayList<>();

            for (EmailRecipientsDTO recipient : recipients) {
                String recipientEmail = recipient.getRecipientEmail();
                if (recipientEmail == null) {
                    continue;
                }

                switch (recipient.getRecipientType().toUpperCase()) {
                    case "TO":
                        toList.add(recipientEmail);
                        break;
                    case "CC":
                        ccList.add(recipientEmail);
                        break;
                    case "BCC":
                        bccList.add(recipientEmail);
                        break;
                }
            }

            if (!toList.isEmpty()) {
                ObjectMapper mapper = new ObjectMapper();
                ObjectNode requestBody = mapper.createObjectNode();

                ObjectNode senderNode = mapper.createObjectNode();
                senderNode.put("email", senderEmail);
                senderNode.put("name", email.getSender().getUsername());
                requestBody.set("sender", senderNode);

                ArrayNode toArray = mapper.createArrayNode();
                for (String toEmail : toList) {
                    ObjectNode emailNode = mapper.createObjectNode();
                    emailNode.put("email", toEmail);
                    toArray.add(emailNode);
                }
                requestBody.set("to", toArray);

                if (!ccList.isEmpty()) {
                    ArrayNode ccArray = mapper.createArrayNode();
                    for (String ccEmail : ccList) {
                        ObjectNode emailNode = mapper.createObjectNode();
                        emailNode.put("email", ccEmail);
                        ccArray.add(emailNode);
                    }
                    requestBody.set("cc", ccArray);
                }

                if (!bccList.isEmpty()) {
                    ArrayNode bccArray = mapper.createArrayNode();
                    for (String bccEmail : bccList) {
                        ObjectNode emailNode = mapper.createObjectNode();
                        emailNode.put("email", bccEmail);
                        bccArray.add(emailNode);
                    }
                    requestBody.set("bcc", bccArray);
                }

                requestBody.put("subject", email.getSubject());

                String htmlContent = email.getBody();
                if (!htmlContent.trim().startsWith("<")) {
                    htmlContent = "<html><body>" + htmlContent.replace("\n", "<br>") + "</body></html>";
                } else {
                    htmlContent = htmlContent.replace("\n", "<br>");
                }

                ArrayNode attachmentArray = mapper.createArrayNode();
                for (EmailAttachment attachment : email.getAttachments()) {
                    ObjectNode attachmentNode = mapper.createObjectNode();
                    attachmentNode.put("name", attachment.getFileName());
                    attachmentNode.put("url", attachment.getFileUrl());
                    if (attachment.getInline() != null && attachment.getInline() && attachment.getCid() != null) {
                        htmlContent = htmlContent.replace("cid:" + attachment.getCid(), attachment.getFileUrl());
                        attachmentArray.add(attachmentNode);
                    } else {
                        attachmentArray.add(attachmentNode);
                    }
                }
                if (!attachmentArray.isEmpty()) {
                    requestBody.set("attachment", attachmentArray);
                }

                requestBody.put("htmlContent", htmlContent);
                requestBody.put("textContent", email.getBody().replaceAll("<[^>]+>", ""));

                String requestBodyJson = mapper.writeValueAsString(requestBody);
                HttpEntity<String> request = new HttpEntity<>(requestBodyJson, headers);

            }
        } catch (Exception e) {
            for (EmailRecipients recipient : emailRecipientRepository.findByEmailEmailId(email.getEmailId())) {
                recipient.setStatus(RecipientStatus.FAILED);
                emailRecipientRepository.save(recipient);
            }
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    private void addSenderToBrevo(String email, String name) {
        try {
            HttpHeaders headers = new HttpHeaders();

            headers.set("Content-Type", "application/json");

            ObjectMapper mapper = new ObjectMapper();
            ObjectNode requestBody = mapper.createObjectNode();
            requestBody.put("email", email);
            requestBody.put("name", name != null ? name : "Unknown Sender");

            String requestBodyJson = mapper.writeValueAsString(requestBody);
            HttpEntity<String> request = new HttpEntity<>(requestBodyJson, headers);


        } catch (Exception e) {
            throw new RuntimeException("Failed to add sender to Brevo: " + e.getMessage(), e);
        }
    }

    private void saveToSentFolder(MimeMessage message, String senderEmail, String smtpPassword) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.imap.host", "imap.mailix.vn");
        props.put("mail.imap.port", "993");
        props.put("mail.imap.ssl.enable", "true");
        props.put("mail.imap.auth", "true");
        props.put("mail.debug", "true"); // Bật debug IMAP

        // Create session with hardcoded credentials
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, smtpPassword);
            }
        });

        // Connect to IMAP store
        Store store = session.getStore("imaps");
        try {
            store.connect("imap.mailix.vn", senderEmail, smtpPassword);

            // Open Sent folder
            jakarta.mail.Folder sentFolder = store.getFolder("Sent");
            if (!sentFolder.exists()) {
                sentFolder.create(jakarta.mail.Folder.HOLDS_MESSAGES);
            }
            sentFolder.open(jakarta.mail.Folder.READ_WRITE);

            // Set SEEN flag and append email
            message.setFlag(Flags.Flag.SEEN, true);
            sentFolder.appendMessages(new Message[]{message});

            // Close folder and store
            sentFolder.close(false);
        } finally {
            if (store.isConnected()) {
                store.close();
            }
        }
        System.out.println("Email saved to Sent folder on MIAB IMAP: " + senderEmail);
    }

    private EmailsDTO toDTO(Emails email) {
        EmailsDTO dto = new EmailsDTO();
        dto.setEmailId(email.getEmailId());
        // ⚠️ Kiểm tra null để tránh lỗi với mail từ người ngoài
        if (email.getSender() != null) {
            dto.setSenderId(email.getSender().getUserId());
            dto.setSenderEmail(email.getSender().getEmail());
        } else {
            dto.setSenderId(null);
            dto.setSenderEmail(email.getSenderEmail()); // fallback từ cột sender_email
        }
        dto.setSubject(email.getSubject());
        dto.setBody(email.getBody());
        dto.setIsStarred(email.getStarred());
        dto.setIsDeleted(email.getDeleted());
        dto.setIsSpam(email.getSpam());
        dto.setFolder(email.getFolder().toString());
        dto.setParentEmailId(email.getParentEmail() != null ? email.getParentEmail().getEmailId() : null);
        dto.setCreatedAt(email.getCreatedAt());
        dto.setDeletedAt(email.getDeletedAt());
        dto.setSentAt(email.getSentAt());
        dto.setScheduledAt(email.getScheduledAt());
        dto.setRead(email.getRead());

        List<EmailRecipients> recipients = emailRecipientRepository.findByEmailEmailId(email.getEmailId());
        List<String> toEmails = recipients.stream()
                .filter(r -> r.getRecipientType() != null &&
                        "TO".equalsIgnoreCase(r.getRecipientType().getTypeName()))
                .map(EmailRecipients::getRecipientEmail)
                .collect(Collectors.toList());
        List<String> ccEmails = recipients.stream()
                .filter(r -> "CC".equalsIgnoreCase(r.getRecipientType().getTypeName()))
                .map(EmailRecipients::getRecipientEmail)
                .collect(Collectors.toList());
        List<String> bccEmails = recipients.stream()
                .filter(r -> "BCC".equalsIgnoreCase(r.getRecipientType().getTypeName()))
                .map(EmailRecipients::getRecipientEmail)
                .collect(Collectors.toList());

        dto.setToEmails(toEmails);
        dto.setCcEmails(ccEmails);
        dto.setBccEmails(bccEmails);

        List<EmailAttachment> attachments = emailAttachmentRepository.findByEmailEmailId(email.getEmailId());
        List<EmailAttachmentDTO> attachmentDTOs = attachments.stream().map(attachment -> {
            EmailAttachmentDTO attachmentDTO = new EmailAttachmentDTO();
            attachmentDTO.setAttachmentId(attachment.getAttachmentId());
            attachmentDTO.setFileName(attachment.getFileName());
            attachmentDTO.setFileUrl(attachment.getFileUrl());
            attachmentDTO.setFileType(attachment.getFileType());
            attachmentDTO.setFileSize(attachment.getFileSize());
            attachmentDTO.setInline(attachment.getInline());
            attachmentDTO.setCid(attachment.getCid());
            return attachmentDTO;
        }).collect(Collectors.toList());
        dto.setAttachments(attachmentDTOs);

        return dto;
    }



    private long calculateEmailSize(Emails email) {
        long size = 0;
        try {
            if (email.getSubject() != null) {
                size += email.getSubject().getBytes("UTF-8").length;
            }
            if (email.getBody() != null) {
                size += email.getBody().getBytes("UTF-8").length;
            }
            for (EmailAttachment attachment : email.getAttachments()) {
                if (attachment.getFileSize() != null) {
                    size += attachment.getFileSize();
                }
            }
        } catch (UnsupportedEncodingException e) {
            if (email.getSubject() != null) {
                size += email.getSubject().getBytes().length;
            }
            if (email.getBody() != null) {
                size += email.getBody().getBytes().length;
            }
            for (EmailAttachment attachment : email.getAttachments()) {
                if (attachment.getFileSize() != null) {
                    size += attachment.getFileSize();
                }
            }
        }
        return size;
    }


}