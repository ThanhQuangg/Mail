package com.ntq.mailserver.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntq.mailserver.dto.EmailAliasesDTO;
import com.ntq.mailserver.dto.UsersDTO;
import com.ntq.mailserver.entity.EmailAliases;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.EmailAliasesRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.EmailAliasesService;
import com.ntq.mailserver.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailAliasesServiceImpl implements EmailAliasesService {

    private static final Logger logger = LoggerFactory.getLogger(EmailAliasesServiceImpl.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private EmailAliasesRepository emailAliasesRepository;

    @Autowired
    private UserRepository usersRepository;



    @Autowired
    private EmailService emailService;

    

    @Override
    public EmailAliasesDTO createEmailAlias(EmailAliasesDTO emailAliasesDTO) {
        // 1. Kiểm tra user tồn tại
        Users user = usersRepository.findById(emailAliasesDTO.getUser().getUserId())
                .orElseThrow(() -> {
                    logger.error("User not found with ID: {}", emailAliasesDTO.getUser().getUserId());
                    return new RuntimeException("User not found with ID: " + emailAliasesDTO.getUser().getUserId());
                });

        String aliasEmail = emailAliasesDTO.getAliasEmail();

        // 2. Kiểm tra aliasEmail không trùng với primaryEmail của user
        if (aliasEmail.equals(user.getEmail())) {
            logger.error("Alias email {} cannot be the same as user's primary email", aliasEmail);
            throw new RuntimeException("Alias email cannot be the same as user's primary email: " + aliasEmail);
        }

        // 3. Kiểm tra aliasEmail không trùng với primaryEmail của bất kỳ user nào
        if (usersRepository.existsByEmail(aliasEmail)) {
            logger.error("Alias email {} is already used as a primary email by another user", aliasEmail);
            throw new RuntimeException("Alias email is already used as a primary email: " + aliasEmail);
        }

        // 4. Kiểm tra aliasEmail đã tồn tại (dưới dạng alias)
        if (emailAliasesRepository.existsByAliasEmail(aliasEmail)) {
            logger.error("Email alias already exists: {}", aliasEmail);
            throw new RuntimeException("Email alias already exists: " + aliasEmail);
        }

        // 5. Giới hạn số lượng alias (tối đa 3 alias mỗi user)
        long aliasCount = emailAliasesRepository.countByUserUserId(user.getUserId());
        if (aliasCount >= 3) {
            logger.error("User ID {} has reached the maximum limit of 3 email aliases", user.getUserId());
            throw new RuntimeException("User has reached the maximum limit of 3 email aliases.");
        }

        // 6. Tạo và lưu alias
        EmailAliases emailAlias = new EmailAliases();
        emailAlias.setUser(user);
        emailAlias.setAliasEmail(aliasEmail);
        emailAlias.setCreatedAt(LocalDateTime.now());

        // Thiết lập receiveOnly (Giữ lại logic này nếu MIAB cần biết alias chỉ để nhận hay cả gửi)
        emailAlias.setReceiveOnly(emailAliasesDTO.getReceiveOnly() != null ? emailAliasesDTO.getReceiveOnly() : true);

        EmailAliases savedAlias = emailAliasesRepository.save(emailAlias);
        logger.info("Created email alias {} for userId: {}", savedAlias.getAliasEmail(), user.getUserId());

        // 7. Gọi hàm xử lý MIAB (thêm alias vào MIAB)
        // *** Thêm logic gọi API hoặc dịch vụ MIAB ở đây ***
        // Ví dụ: miabService.addAlias(aliasEmail, user.getEmail());
        // Nếu MIAB được quản lý bên ngoài, bước này có thể là gọi một HTTP Client.

        // 8. Trả về DTO
        // Loại bỏ addToContacts và addToSenders khỏi DTO
        // Giả sử toDTO(savedAlias) là đủ nếu không cần các trường Brevo
        return toDTO(savedAlias);
    }





    @Override
    public void deleteEmailAlias(Integer aliasId) {
        EmailAliases emailAlias = emailAliasesRepository.findById(aliasId)
                .orElseThrow(() -> {
                    logger.error("Email alias not found with ID: {}", aliasId);
                    return new RuntimeException("Email alias not found with ID: " + aliasId);
                });

        // Xóa khỏi danh sách senders nếu đã thêm
        if (emailAlias.getSenderId() != null) {
            try {
                logger.info("Deleted sender with ID {} from Brevo", emailAlias.getSenderId());
            } catch (Exception e) {
                logger.error("Failed to delete sender with ID {} from Brevo: {}", emailAlias.getSenderId(), e.getMessage());
                // Tiếp tục xóa alias ngay cả khi xóa sender thất bại
            }
        }

        emailAliasesRepository.delete(emailAlias);
        logger.info("Deleted email alias {} for userId: {}", emailAlias.getAliasEmail(), emailAlias.getUser().getUserId());
    }

    @Override
    public Page<EmailAliasesDTO> getEmailAliasesByUserId(Integer userId, Pageable pageable) {
        if (!usersRepository.existsById(userId)) {
            logger.error("User not found with ID: {}", userId);
            throw new RuntimeException("User not found with ID: " + userId);
        }

        return emailAliasesRepository.findByUserUserId(userId, pageable)
                .map(emailAlias -> toDTO(emailAlias));
    }

    @Override
    public Page<EmailAliasesDTO> getAllEmailAliases(Pageable pageable) {
        return emailAliasesRepository.findAll(pageable)
                .map(emailAlias -> toDTO(emailAlias));
    }

    @Override
    public void sendEmailFromAlias(String aliasEmail, String toEmail, String subject, String body) {
        try {


            // Gọi forwardEmailToPrimary trực tiếp
            emailService.forwardEmailToPrimary(toEmail, aliasEmail, subject, body, null);
            logger.info("Sent email from alias {} to {}", aliasEmail, toEmail);
        } catch (Exception e) {
            logger.error("Failed to send email from alias {}: {}", aliasEmail, e.getMessage());
            throw new RuntimeException("Failed to send email from alias " + aliasEmail + ": " + e.getMessage(), e);
        }
    }



    private EmailAliasesDTO toDTO(EmailAliases emailAlias) {
        EmailAliasesDTO dto = new EmailAliasesDTO();
        dto.setAliasId(emailAlias.getAliasId());
        dto.setUser(new UsersDTO());
        dto.getUser().setUserId(emailAlias.getUser().getUserId());
        dto.setAliasEmail(emailAlias.getAliasEmail());
        dto.setCreatedAt(emailAlias.getCreatedAt().toString());
        dto.setReceiveOnly(emailAlias.getReceiveOnly());
        return dto;
    }
}