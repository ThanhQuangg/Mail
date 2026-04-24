//package com.ntq.mailserver.serviceimpl;
//
//import com.ntq.mailserver.config.EmailConfig;
//import com.ntq.mailserver.dto.EmailsDTO;
//import com.ntq.mailserver.dto.EmailAttachmentDTO;
//import com.ntq.mailserver.dto.EmailRecipientsDTO;
//import com.ntq.mailserver.entity.Emails;
//import com.ntq.mailserver.entity.EmailAttachment;
//import com.ntq.mailserver.entity.EmailRecipients;
//import com.ntq.mailserver.entity.Users;
//import com.ntq.mailserver.enums.Folder;
//import com.ntq.mailserver.enums.RecipientStatus;
//import com.ntq.mailserver.repository.EmailAttachmentRepository;
//import com.ntq.mailserver.repository.EmailRecipientRepository;
//import com.ntq.mailserver.repository.EmailRepository;
//import com.ntq.mailserver.repository.UserRepository;
//import com.ntq.mailserver.service.CloudinaryService;
//import com.ntq.mailserver.service.MIABEmailService;
//import jakarta.activation.DataHandler;
//import jakarta.mail.*;
//import jakarta.mail.internet.InternetAddress;
//import jakarta.mail.internet.MimeBodyPart;
//import jakarta.mail.internet.MimeMessage;
//import jakarta.mail.internet.MimeMultipart;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.io.IOException;
//import java.net.URL;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//import java.util.Properties;
//
//@Service
//@Transactional
//public class MIABEmailServiceImpl implements MIABEmailService {
//
//    @Autowired
//    private EmailConfig emailConfig;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private EmailRepository emailRepository;
//
//    @Autowired
//    private EmailRecipientRepository emailRecipientRepository;
//
//    @Autowired
//    private EmailAttachmentRepository emailAttachmentRepository;
//
//    @Autowired
//    private CloudinaryService cloudinaryService;
//
//    @Override
//    public void syncEmailsFromMIAB(String email) {
//        Users user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
//
//        Properties props = new Properties();
//        props.put("mail.imap.host", emailConfig.getImapHost());
//        props.put("mail.imap.port", emailConfig.getImapPort());
//        props.put("mail.imap.ssl.enable", String.valueOf(emailConfig.isImapSslEnabled()));
//        props.put("mail.imap.auth", "true");
//
//        Session session = Session.getInstance(props, new Authenticator() {
//            @Override
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(user.getEmail(), user.getPassword());
//            }
//        });
//
//        try {
//            Store store = session.getStore("imaps");
//            store.connect(emailConfig.getImapHost(), user.getEmail(), user.getPassword());
//
//            // Use jakarta.mail.Folder for IMAP folders
//            jakarta.mail.Folder[] imapFolders = store.getDefaultFolder().list();
//            for (jakarta.mail.Folder imapFolder : imapFolders) {
//                if ((imapFolder.getType() & jakarta.mail.Folder.HOLDS_MESSAGES) != 0) {
//                    imapFolder.open(jakarta.mail.Folder.READ_ONLY);
//                    Message[] messages = imapFolder.getMessages();
//
//                    for (Message message : messages) {
//                        String messageId = getMessageId(message);
//                        if (messageId != null && !emailRepository.existsByMessageId(messageId)) {
//                            EmailsDTO emailDTO = convertMessageToDTO(message, imapFolder, user);
//                            if (emailDTO != null) {
//                                createEmailFromMIAB(emailDTO);
//                            }
//                        }
//                    }
//                    imapFolder.close(false);
//                }
//            }
//
//            store.close();
//            System.out.println("MIAB synchronization completed successfully for user: " + email);
//        } catch (MessagingException e) {
//            throw new RuntimeException("Messaging error during MIAB sync for user " + email + ": " + e.getMessage(), e);
//        } catch (Exception e) {
//            throw new RuntimeException("Unexpected error during MIAB sync for user " + email + ": " + e.getMessage(), e);
//        }
//    }
//
//    @Override
//    public void sendEmailViaMIAB(Integer emailId) {
//        Emails email = emailRepository.findById(emailId)
//                .orElseThrow(() -> new RuntimeException("Email not found with ID: " + emailId));
//
//        Users sender = email.getSender();
//        String senderEmail = email.getSenderEmail();
//        String senderName = sender.getUsername();
//
//        Properties props = new Properties();
//        props.put("mail.smtp.host", emailConfig.getSmtpHost());
//        props.put("mail.smtp.port", emailConfig.getSmtpPort());
//        props.put("mail.smtp.auth", "true");
////        props.put("mail.smtp.starttls.enable", String.valueOf(emailConfig.isSmtpStartTlsEnabled()));
//
//        Session session = Session.getInstance(props, new Authenticator() {
//            @Override
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(sender.getEmail(), sender.getPassword());
//            }
//        });
//
//        try {
//            MimeMessage message = new MimeMessage(session);
//            message.setFrom(new InternetAddress(senderEmail, senderName));
//
//            List<EmailRecipients> recipients = emailRecipientRepository.findByEmailEmailId(emailId);
//            for (EmailRecipients recipient : recipients) {
//                String recipientEmail = recipient.getRecipientEmail();
//                if (recipientEmail != null) {
//                    switch (recipient.getRecipientType().toUpperCase()) {
//                        case "TO":
//                            message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
//                            break;
//                        case "CC":
//                            message.addRecipient(Message.RecipientType.CC, new InternetAddress(recipientEmail));
//                            break;
//                        case "BCC":
//                            message.addRecipient(Message.RecipientType.BCC, new InternetAddress(recipientEmail));
//                            break;
//                    }
//                }
//            }
//
//            message.setSubject(email.getSubject());
//            message.setSentDate(new Date());
//
//            String htmlContent = email.getBody();
//            if (!htmlContent.trim().startsWith("<")) {
//                htmlContent = "<html><body>" + htmlContent.replace("\n", "<br>") + "</body></html>";
//            }
//
//            if (email.getAttachments() != null && !email.getAttachments().isEmpty()) {
//                MimeBodyPart textPart = new MimeBodyPart();
//                textPart.setContent(htmlContent, "text/html; charset=utf-8");
//
//                MimeMultipart multipart = new MimeMultipart();
//                multipart.addBodyPart(textPart);
//
//                for (EmailAttachment attachment : email.getAttachments()) {
//                    MimeBodyPart attachmentPart = new MimeBodyPart();
//                    attachmentPart.setFileName(attachment.getFileName());
//                    attachmentPart.setDataHandler(new DataHandler(new URL(attachment.getFileUrl()).openStream(), attachment.getFileType()));
//                    if (Boolean.TRUE.equals(attachment.getInline()) && attachment.getCid() != null) {
//                        attachmentPart.setHeader("Content-ID", "<" + attachment.getCid() + ">");
//                        htmlContent = htmlContent.replace("cid:" + attachment.getCid(), attachment.getFileUrl());
//                    }
//                    multipart.addBodyPart(attachmentPart);
//                }
//
//                message.setContent(multipart);
//            } else {
//                message.setContent(htmlContent, "text/html; charset=utf-8");
//            }
//
//            // Send email
//            Transport.send(message);
//
//            // Update email status
//            email.setSentAt(LocalDateTime.now());
//            email.setFolder(Folder.SENT);
//            email.setMessageId(message.getMessageID());
//            emailRepository.save(email);
//
//            // Update recipient status
//            for (EmailRecipients recipient : recipients) {
//                recipient.setStatus(RecipientStatus.SENT);
//                emailRecipientRepository.save(recipient);
//            }
//
//            // Save email to Sent folder on MIAB
//            saveToSentFolder(message, sender.getEmail());
//
//            System.out.println("Email sent successfully via MIAB SMTP: " + senderEmail);
//        } catch (MessagingException e) {
//            for (EmailRecipients recipient : recipients) {
//                recipient.setStatus(RecipientStatus.FAILED);
//                emailRecipientRepository.save(recipient);
//            }
//            throw new RuntimeException("Failed to send email via MIAB: " + e.getMessage(), e);
//        } catch (Exception e) {
//            for (EmailRecipients recipient : recipients) {
//                recipient.setStatus(RecipientStatus.FAILED);
//                emailRecipientRepository.save(recipient);
//            }
//            throw new RuntimeException("Unexpected error while sending email via MIAB: " + e.getMessage(), e);
//        }
//    }
//
//    private void saveToSentFolder(MimeMessage message, String email) throws MessagingException {
//        Users user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
//
//        Properties props = new Properties();
//        props.put("mail.imap.host", emailConfig.getImapHost());
//        props.put("mail.imap.port", emailConfig.getImapPort());
//        props.put("mail.imap.ssl.enable", String.valueOf(emailConfig.isImapSslEnabled()));
//        props.put("mail.imap.auth", "true");
//
//        Session session = Session.getInstance(props, new Authenticator() {
//            @Override
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(user.getEmail(), user.getPassword());
//            }
//        });
//
//        Store store = session.getStore("imaps");
//        store.connect(emailConfig.getImapHost(), user.getEmail(), user.getPassword());
//
//        jakarta.mail.Folder sentFolder = store.getFolder("Sent");
//        sentFolder.open(jakarta.mail.Folder.READ_WRITE);
//        message.setFlag(Flags.Flag.SEEN, true);
//        sentFolder.appendMessages(new Message[]{message});
//        sentFolder.close(false);
//        store.close();
//        System.out.println("Email saved to Sent folder on MIAB IMAP: " + email);
//    }
//
//    private EmailsDTO convertMessageToDTO(Message message, jakarta.mail.Folder imapFolder, Users user) throws MessagingException, IOException {
//        EmailsDTO emailDTO = new EmailsDTO();
//        emailDTO.setSenderId(user.getUserId());
//        emailDTO.setSenderEmail(message.getFrom()[0].toString());
//        emailDTO.setSubject(message.getSubject() != null ? message.getSubject() : "");
//        emailDTO.setCreatedAt(LocalDateTime.ofInstant(message.getReceivedDate().toInstant(), ZoneId.of("Asia/Ho_Chi_Minh")));
//        emailDTO.setSentAt(message.getSentDate() != null ? LocalDateTime.ofInstant(message.getSentDate().toInstant(), ZoneId.of("Asia/Ho_Chi_Minh")) : null);
//        emailDTO.setRead(message.isSet(Flags.Flag.SEEN));
////        emailDTO.setStarred(message.isSet(Flags.Flag.FLAGGED));
//        emailDTO.setMessageId(getMessageId(message));
//
//        // Map IMAP folder to com.ntq.mailserver.enums.Folder
//        String folderName = imapFolder.getName().toUpperCase();
//        Folder folder; // This refers to com.ntq.mailserver.enums.Folder
//        switch (folderName) {
//            case "INBOX":
//                folder = Folder.INBOX;
//                break;
//            case "SENT":
//                folder = Folder.SENT;
//                break;
//            case "TRASH":
//                folder = Folder.TRASH;
//                break;
//            case "SPAM":
//            case "JUNK":
//                folder = Folder.SPAM;
//                break;
//            case "DRAFTS":
//                folder = Folder.DRAFTS;
//                break;
//            default:
//                folder = Folder.INBOX;
//        }
//        emailDTO.setFolder(folder.toString());
//
//        // Recipients
//        List<String> toEmails = new ArrayList<>();
//        List<String> ccEmails = new ArrayList<>();
//        List<String> bccEmails = new ArrayList<>();
//
//        if (message.getRecipients(Message.RecipientType.TO) != null) {
//            for (Address address : message.getRecipients(Message.RecipientType.TO)) {
//                toEmails.add(address.toString());
//            }
//        }
//        if (message.getRecipients(Message.RecipientType.CC) != null) {
//            for (Address address : message.getRecipients(Message.RecipientType.CC)) {
//                ccEmails.add(address.toString());
//            }
//        }
//        if (message.getRecipients(Message.RecipientType.BCC) != null) {
//            for (Address address : message.getRecipients(Message.RecipientType.BCC)) {
//                bccEmails.add(address.toString());
//            }
//        }
//        emailDTO.setToEmails(toEmails);
//        emailDTO.setCcEmails(ccEmails);
//        emailDTO.setBccEmails(bccEmails);
//
//        // Email content
//        String content = getTextFromMessage(message);
//        emailDTO.setBody(content);
//
//        // Attachments
//        List<EmailAttachmentDTO> attachments = new ArrayList<>();
//        if (message.getContent() instanceof Multipart) {
//            Multipart multipart = (Multipart) message.getContent();
//            for (int i = 0; i < multipart.getCount(); i++) {
//                BodyPart bodyPart = multipart.getBodyPart(i);
//                if (Part.ATTACHMENT.equalsIgnoreCase(bodyPart.getDisposition()) || bodyPart.getFileName() != null) {
//                    EmailAttachmentDTO attachmentDTO = new EmailAttachmentDTO();
//                    attachmentDTO.setFileName(bodyPart.getFileName());
//                    attachmentDTO.setFileType(bodyPart.getContentType());
//                    attachmentDTO.setFileSize((long) bodyPart.getSize());
//                    attachmentDTO.setInline(false);
//
//                    String fileUrl = uploadAttachmentToCloudinary(bodyPart);
//                    attachmentDTO.setFileUrl(fileUrl);
//
//                    attachments.add(attachmentDTO);
//                } else if (bodyPart.isMimeType("image/*") && bodyPart.getHeader("Content-ID") != null) {
//                    EmailAttachmentDTO attachmentDTO = new EmailAttachmentDTO();
//                    attachmentDTO.setFileName(bodyPart.getFileName() != null ? bodyPart.getFileName() : "inline-image");
//                    attachmentDTO.setFileType(bodyPart.getContentType());
//                    attachmentDTO.setFileSize((long) bodyPart.getSize());
//                    attachmentDTO.setInline(true);
//                    attachmentDTO.setCid(bodyPart.getHeader("Content-ID")[0].replaceAll("[<>]", ""));
//
//                    String fileUrl = uploadAttachmentToCloudinary(bodyPart);
//                    attachmentDTO.setFileUrl(fileUrl);
//
//                    attachments.add(attachmentDTO);
//                }
//            }
//        }
//        emailDTO.setAttachments(attachments);
//
//        return emailDTO;
//    }
//
//    private String getMessageId(Message message) throws MessagingException {
//        String[] messageIdHeader = message.getHeader("Message-ID");
//        return messageIdHeader != null && messageIdHeader.length > 0 ? messageIdHeader[0] : null;
//    }
//
//    private String getTextFromMessage(Message message) throws MessagingException, IOException {
//        if (message.isMimeType("text/plain")) {
//            return message.getContent().toString();
//        } else if (message.isMimeType("text/html")) {
//            return message.getContent().toString();
//        } else if (message.isMimeType("multipart/*")) {
//            return getTextFromMimeMultipart((Multipart) message.getContent());
//        }
//        return "";
//    }
//
//    private String getTextFromMimeMultipart(MimeMultipart mimeMultipart) throws MessagingException, IOException {
//        StringBuilder result = new StringBuilder();
//        int count = mimeMultipart.getCount();
//        for (int i = 0; i < count; i++) {
//            BodyPart bodyPart = mimeMultipart.getBodyPart(i);
//            if (bodyPart.isMimeType("text/plain")) {
//                result.append(bodyPart.getContent());
//                break;
//            } else if (bodyPart.isMimeType("text/html")) {
//                result.append(bodyPart.getContent());
//            } else if (bodyPart.getContent() instanceof MimeMultipart) {
//                result.append(getTextFromMimeMultipart((MimeMultipart) bodyPart.getContent()));
//            }
//        }
//        return result.toString();
//    }
//
//    private String uploadAttachmentToCloudinary(BodyPart bodyPart) throws MessagingException, IOException {
//        return cloudinaryService.upload(bodyPart.getInputStream(), bodyPart.getFileName());
//    }
//
//    private Emails createEmailFromMIAB(EmailsDTO emailsDTO) {
//        Users sender = userRepository.findById(emailsDTO.getSenderId())
//                .orElseThrow(() -> new RuntimeException("Sender not found with ID: " + emailsDTO.getSenderId()));
//
//        Emails email = new Emails();
//        email.setSender(sender);
//        email.setSenderEmail(emailsDTO.getSenderEmail());
//        email.setSubject(emailsDTO.getSubject());
//        email.setBody(emailsDTO.getBody());
//        email.setStarred(emailsDTO.getIsStarred() != null ? emailsDTO.getIsStarred() : false);
//        email.setDeleted(emailsDTO.getIsDeleted() != null ? emailsDTO.getIsDeleted() : false);
//        email.setSpam(emailsDTO.getIsSpam() != null ? emailsDTO.getIsSpam() : false);
//        email.setFolder(Folder.valueOf(emailsDTO.getFolder().toUpperCase()));
//        email.setCreatedAt(emailsDTO.getCreatedAt() != null ? emailsDTO.getCreatedAt() : LocalDateTime.now());
//        email.setSentAt(emailsDTO.getSentAt());
//        email.setRead(emailsDTO.getRead() != null ? emailsDTO.getRead() : false);
//        email.setMessageId(emailsDTO.getMessageId());
//
//        if (emailsDTO.getParentEmailId() != null) {
//            email.setParentEmail(new Emails());
//            email.getParentEmail().setEmailId(emailsDTO.getParentEmailId());
//        }
//
//        // Handle attachments
//        if (emailsDTO.getAttachments() != null && !emailsDTO.getAttachments().isEmpty()) {
//            List<EmailAttachment> attachments = new ArrayList<>();
//            for (EmailAttachmentDTO attachmentDTO : emailsDTO.getAttachments()) {
//                EmailAttachment attachment = new EmailAttachment();
//                attachment.setEmail(email);
//                attachment.setFileName(attachmentDTO.getFileName());
//                attachment.setFileUrl(attachmentDTO.getFileUrl());
//                attachment.setFileType(attachmentDTO.getFileType());
//                attachment.setFileSize(attachmentDTO.getFileSize());
//                attachment.setInline(attachmentDTO.getInline());
//                attachment.setCid(attachmentDTO.getCid());
//                attachments.add(attachment);
//            }
//            email.setAttachments(attachments);
//        }
//
//        Emails savedEmail = emailRepository.save(email);
//
//        // Handle recipients
//        if (emailsDTO.getToEmails() != null && !emailsDTO.getToEmails().isEmpty()) {
//            for (String recipientEmail : emailsDTO.getToEmails()) {
//                EmailRecipients recipient = new EmailRecipients();
//                recipient.setEmail(savedEmail);
//                recipient.setRecipientEmail(recipientEmail);
//                recipient.setRecipientType("TO");
//                recipient.setStatus(RecipientStatus.SENT);
//                emailRecipientRepository.save(recipient);
//            }
//        }
//
//        if (emailsDTO.getCcEmails() != null && !emailsDTO.getCcEmails().isEmpty()) {
//            for (String recipientEmail : emailsDTO.getCcEmails()) {
//                EmailRecipients recipient = new EmailRecipients();
//                recipient.setEmail(savedEmail);
//                recipient.setRecipientEmail(recipientEmail);
//                recipient.setRecipientType("CC");
//                recipient.setStatus(RecipientStatus.SENT);
//                emailRecipientRepository.save(recipient);
//            }
//        }
//
//        if (emailsDTO.getBccEmails() != null && !emailsDTO.getBccEmails().isEmpty()) {
//            for (String recipientEmail : emailsDTO.getBccEmails()) {
//                EmailRecipients recipient = new EmailRecipients();
//                recipient.setEmail(savedEmail);
//                recipient.setRecipientEmail(recipientEmail);
//                recipient.setRecipientType("BCC");
//                recipient.setStatus(RecipientStatus.SENT);
//                emailRecipientRepository.save(recipient);
//            }
//        }
//
//        return savedEmail;
//    }
//}