package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailRecipientsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmailRecipientService {
    EmailRecipientsDTO createEmailRecipient(EmailRecipientsDTO emailRecipientsDTO);
    void deleteEmailRecipient(Integer id);
    EmailRecipientsDTO getEmailRecipientById(Integer id);
    List<EmailRecipientsDTO> getEmailRecipientsByEmailId(Integer emailId);
    Page<EmailRecipientsDTO> getAllEmailRecipients(Pageable pageable);
}