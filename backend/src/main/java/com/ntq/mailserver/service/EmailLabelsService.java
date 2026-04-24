package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailLabelsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmailLabelsService {
    EmailLabelsDTO createEmailLabel(EmailLabelsDTO emailLabelsDTO);
    void deleteEmailLabel(Integer labelId);
    EmailLabelsDTO getEmailLabelById(Integer labelId);
    Page<EmailLabelsDTO> getAllEmailLabels(Pageable pageable);
}