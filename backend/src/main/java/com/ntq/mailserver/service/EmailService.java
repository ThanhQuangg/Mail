package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailsDTO;
import com.ntq.mailserver.dto.ForwardEmailRequest;
import com.ntq.mailserver.dto.UpdateEmailRequest;
import com.ntq.mailserver.entity.Users;
import jakarta.mail.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface EmailService {

    EmailsDTO createEmail(EmailsDTO emailsDTO);

    EmailsDTO updateEmail(Integer emailId, UpdateEmailRequest updateRequest);

    void deleteEmail(Integer emailId);

    EmailsDTO getEmailById(Integer emailId);

    Page<EmailsDTO> getEmailsByUserIdAndFolder(Integer userId, String folder, Pageable pageable);

    Page<EmailsDTO> getEmailsByRefIdAndFolder(String refId, String folder, Pageable pageable);

    Page<EmailsDTO> getEmailsByEmailAndFolder(String email, String folder, Pageable pageable);

    void sendEmail(Integer emailId);

    EmailsDTO sendEmailViaMIAB(EmailsDTO emailsDTO);

    void forwardEmail(Integer emailId, ForwardEmailRequest forwardRequest);

    EmailsDTO sendEmailToGroup(Integer groupId, EmailsDTO emailsDTO);

    EmailsDTO scheduleEmail(EmailsDTO emailsDTO);

    void forwardEmailToPrimary(String toEmail, String fromEmail, String subject, String body, Integer parentEmailId);

    EmailsDTO markEmailAsRead(Integer emailId, Boolean isRead);

    Long getUnreadEmailCount(Integer userId, String folder);

    void syncEmails1();

    void processSingleMessage(Message message, String imapUsername, String folderName, Users user) throws Exception;

    Map<String, Long> getEmailCountsByRefId(String refId);

    Long getUnreadEmailCountByRefId(String refId, String folder);
}