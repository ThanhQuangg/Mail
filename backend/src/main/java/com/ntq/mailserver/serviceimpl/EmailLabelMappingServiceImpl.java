package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.EmailLabelMappingDTO;
import com.ntq.mailserver.dto.EmailLabelsDTO;
import com.ntq.mailserver.dto.EmailsDTO;
import com.ntq.mailserver.entity.EmailLabelMapping;
import com.ntq.mailserver.entity.EmailLabels;
import com.ntq.mailserver.entity.Emails;
import com.ntq.mailserver.repository.EmailLabelMappingRepository;
import com.ntq.mailserver.service.EmailLabelMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmailLabelMappingServiceImpl implements EmailLabelMappingService {

    @Autowired
    private EmailLabelMappingRepository emailLabelMappingRepository;

    @Override
    public EmailLabelMappingDTO createEmailLabelMapping(EmailLabelMappingDTO emailLabelMappingDTO) {
        if (emailLabelMappingRepository.existsByEmailEmailIdAndLabelLabelId(
                emailLabelMappingDTO.getEmail().getEmailId(),
                emailLabelMappingDTO.getLabel().getLabelId())) {
            throw new RuntimeException("Email label mapping already exists for email ID " +
                    emailLabelMappingDTO.getEmail().getEmailId() + " and label ID " +
                    emailLabelMappingDTO.getLabel().getLabelId());
        }

        EmailLabelMapping mapping = new EmailLabelMapping();
        mapping.setEmail(new Emails());
        mapping.getEmail().setEmailId(emailLabelMappingDTO.getEmail().getEmailId());
        mapping.setLabel(new EmailLabels());
        mapping.getLabel().setLabelId(emailLabelMappingDTO.getLabel().getLabelId());

        EmailLabelMapping savedMapping = emailLabelMappingRepository.save(mapping);
        return toDTO(savedMapping);
    }

    @Override
    public void deleteEmailLabelMapping(Integer id) {
        emailLabelMappingRepository.deleteById(id);
    }

    @Override
    public EmailLabelMappingDTO getEmailLabelMappingById(Integer id) {
        EmailLabelMapping mapping = emailLabelMappingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Email label mapping not found with ID: " + id));
        return toDTO(mapping);
    }

    @Override
    public List<EmailLabelMappingDTO> getEmailLabelMappingsByEmailId(Integer emailId) {
        List<EmailLabelMapping> mappings = emailLabelMappingRepository.findByEmailEmailId(emailId);
        return mappings.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<EmailLabelMappingDTO> getEmailLabelMappingsByLabelId(Integer labelId) {
        List<EmailLabelMapping> mappings = emailLabelMappingRepository.findByLabelLabelId(labelId);
        return mappings.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public Page<EmailLabelMappingDTO> getAllEmailLabelMappings(Pageable pageable) {
        return emailLabelMappingRepository.findAll(pageable).map(this::toDTO);
    }

    private EmailLabelMappingDTO toDTO(EmailLabelMapping mapping) {
        EmailLabelMappingDTO dto = new EmailLabelMappingDTO();
        dto.setId(mapping.getId());
        dto.setEmail(new EmailsDTO());
        dto.getEmail().setEmailId(mapping.getEmail().getEmailId());
        dto.setLabel(new EmailLabelsDTO());
        dto.getLabel().setLabelId(mapping.getLabel().getLabelId());
        return dto;
    }
}