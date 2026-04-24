package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.EmailTemplateDTO;
import com.ntq.mailserver.entity.EmailTemplate;
import com.ntq.mailserver.repository.EmailTemplateRepository;
import com.ntq.mailserver.service.EmailTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmailTemplateServiceImpl implements EmailTemplateService {

    @Autowired
    private EmailTemplateRepository emailTemplateRepository;

    @Override
    public List<EmailTemplateDTO> getAllTemplates() {
        return emailTemplateRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EmailTemplateDTO getTemplateById(Integer templateId) {
        EmailTemplate template = emailTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Template not found with ID: " + templateId));
        return toDTO(template);
    }

    @Override
    public EmailTemplateDTO createTemplate(EmailTemplateDTO templateDTO) {
        EmailTemplate template = new EmailTemplate();
        template.setTemplateName(templateDTO.getTemplateName());
        template.setSubject(templateDTO.getSubject());
        template.setBody(templateDTO.getBody());

        EmailTemplate savedTemplate = emailTemplateRepository.save(template);
        return toDTO(savedTemplate);
    }

    @Override
    public EmailTemplateDTO updateTemplate(Integer templateId, EmailTemplateDTO templateDTO) {
        EmailTemplate template = emailTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Template not found with ID: " + templateId));

        template.setTemplateName(templateDTO.getTemplateName());
        template.setSubject(templateDTO.getSubject());
        template.setBody(templateDTO.getBody());

        EmailTemplate updatedTemplate = emailTemplateRepository.save(template);
        return toDTO(updatedTemplate);
    }

    @Override
    public void deleteTemplate(Integer templateId) {
        EmailTemplate template = emailTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Template not found with ID: " + templateId));
        emailTemplateRepository.delete(template);
    }

    private EmailTemplateDTO toDTO(EmailTemplate template) {
        EmailTemplateDTO dto = new EmailTemplateDTO();
        dto.setTemplateId(template.getTemplateId());
        dto.setTemplateName(template.getTemplateName());
        dto.setSubject(template.getSubject());
        dto.setBody(template.getBody());
        dto.setCreatedAt(template.getCreatedAt());
        dto.setUpdatedAt(template.getUpdatedAt());
        return dto;
    }
}