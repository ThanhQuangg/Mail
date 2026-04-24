package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailAliasesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmailAliasesService {

    EmailAliasesDTO createEmailAlias(EmailAliasesDTO emailAliasesDTO);

    void deleteEmailAlias(Integer aliasId);

    Page<EmailAliasesDTO> getEmailAliasesByUserId(Integer userId, Pageable pageable);

    Page<EmailAliasesDTO> getAllEmailAliases(Pageable pageable);

    void sendEmailFromAlias(String aliasEmail, String toEmail, String subject, String body);


}