package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.EmailRecipientsDTO;
import com.ntq.mailserver.entity.EmailRecipients;
import com.ntq.mailserver.entity.Emails;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.enums.RecipientStatus;
import com.ntq.mailserver.repository.EmailRecipientRepository;
import com.ntq.mailserver.repository.EmailRepository;
import com.ntq.mailserver.repository.RecipientTypesRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.EmailRecipientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmailRecipientsServiceImpl implements EmailRecipientService {

    @Autowired
    private EmailRecipientRepository emailRecipientsRepository;

    @Autowired
    private EmailRepository emailsRepository;

    @Autowired
    private UserRepository usersRepository;

    @Autowired
    private RecipientTypesRepository recipientTypesRepository;

    @Override
    public EmailRecipientsDTO createEmailRecipient(EmailRecipientsDTO emailRecipientsDTO) {
        // Tìm email liên quan
        Emails email = emailsRepository.findById(emailRecipientsDTO.getEmailId())
                .orElseThrow(() -> new RuntimeException("Email not found with ID: " + emailRecipientsDTO.getEmailId()));

        // Kiểm tra recipient (nếu có recipientId)
        Users recipient = null;
        if (emailRecipientsDTO.getRecipientId() != null) {
            recipient = usersRepository.findById(emailRecipientsDTO.getRecipientId())
                    .orElseThrow(() -> new RuntimeException("Recipient not found with ID: " + emailRecipientsDTO.getRecipientId()));
            if (emailRecipientsRepository.existsByEmailEmailIdAndRecipientUserId(
                    emailRecipientsDTO.getEmailId(),
                    emailRecipientsDTO.getRecipientId())) {
                throw new RuntimeException("Recipient already exists for email ID: " + emailRecipientsDTO.getEmailId());
            }
        }

        // Kiểm tra recipientEmail (nếu có)
        if (emailRecipientsDTO.getRecipientEmail() != null) {
            if (emailRecipientsRepository.existsByEmailEmailIdAndRecipientEmail(
                    emailRecipientsDTO.getEmailId(),
                    emailRecipientsDTO.getRecipientEmail())) {
                throw new RuntimeException("Recipient email already exists for email ID: " + emailRecipientsDTO.getEmailId());
            }
        }

        // Lấy RecipientType từ DB
        com.ntq.mailserver.entity.RecipientTypes recipientType =
                recipientTypesRepository.findByTypeName(emailRecipientsDTO.getRecipientType().toUpperCase())
                        .orElseThrow(() -> new RuntimeException(
                                "Recipient type not found: " + emailRecipientsDTO.getRecipientType()
                        ));

        // Tạo entity EmailRecipients
        EmailRecipients emailRecipient = new EmailRecipients();
        emailRecipient.setEmail(email);
        emailRecipient.setRecipient(recipient);
        emailRecipient.setRecipientEmail(emailRecipientsDTO.getRecipientEmail());
        emailRecipient.setRecipientType(recipientType);

        // ✅ MẶC ĐỊNH: Email mới nhận vào → INBOX
        emailRecipient.setStatus(RecipientStatus.INBOX);

        // Lưu vào cơ sở dữ liệu
        EmailRecipients savedRecipient = emailRecipientsRepository.save(emailRecipient);
        return toDTO(savedRecipient);
    }

    @Override
    public void deleteEmailRecipient(Integer id) {
        emailRecipientsRepository.deleteById(id);
    }

    @Override
    public EmailRecipientsDTO getEmailRecipientById(Integer id) {
        EmailRecipients emailRecipient = emailRecipientsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Email recipient not found with ID: " + id));
        return toDTO(emailRecipient);
    }

    @Override
    public List<EmailRecipientsDTO> getEmailRecipientsByEmailId(Integer emailId) {
        List<EmailRecipients> recipients = emailRecipientsRepository.findByEmailEmailId(emailId);
        return recipients.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public Page<EmailRecipientsDTO> getAllEmailRecipients(Pageable pageable) {
        return emailRecipientsRepository.findAll(pageable).map(this::toDTO);
    }

    private EmailRecipientsDTO toDTO(EmailRecipients emailRecipient) {
        EmailRecipientsDTO dto = new EmailRecipientsDTO();
        dto.setId(emailRecipient.getId());
        dto.setEmailId(emailRecipient.getEmail().getEmailId());
        dto.setRecipientId(emailRecipient.getRecipient() != null ? emailRecipient.getRecipient().getUserId() : null);
        dto.setRecipientEmail(emailRecipient.getRecipientEmail());

        // ✅ Lấy recipient type từ entity
        if (emailRecipient.getRecipientType() != null) {
            dto.setRecipientType(emailRecipient.getRecipientType().getTypeName());
        }

        // ✅ Lấy status từ enum
        if (emailRecipient.getStatus() != null) {
            dto.setStatus(emailRecipient.getStatus().name());
        }

        return dto;
    }
}