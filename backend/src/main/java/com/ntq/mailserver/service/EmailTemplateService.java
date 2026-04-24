package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailTemplateDTO;

import java.util.List;

public interface EmailTemplateService {

    List<EmailTemplateDTO> getAllTemplates();

    EmailTemplateDTO getTemplateById(Integer templateId);

    // Thêm các phương thức mới
    EmailTemplateDTO createTemplate(EmailTemplateDTO templateDTO);

    EmailTemplateDTO updateTemplate(Integer templateId, EmailTemplateDTO templateDTO);

    void deleteTemplate(Integer templateId);
}