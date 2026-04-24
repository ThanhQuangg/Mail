package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailLabelMappingDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmailLabelMappingService {
    EmailLabelMappingDTO createEmailLabelMapping(EmailLabelMappingDTO emailLabelMappingDTO);
    void deleteEmailLabelMapping(Integer id);
    EmailLabelMappingDTO getEmailLabelMappingById(Integer id);
    List<EmailLabelMappingDTO> getEmailLabelMappingsByEmailId(Integer emailId);
    List<EmailLabelMappingDTO> getEmailLabelMappingsByLabelId(Integer labelId);
    Page<EmailLabelMappingDTO> getAllEmailLabelMappings(Pageable pageable);
}