package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.EmailLabelsDTO;
import com.ntq.mailserver.entity.EmailLabels;
import com.ntq.mailserver.repository.EmailLabelsRepository;
import com.ntq.mailserver.service.EmailLabelsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailLabelsServiceImpl implements EmailLabelsService {

    @Autowired
    private EmailLabelsRepository emailLabelsRepository;

    @Override
    public EmailLabelsDTO createEmailLabel(EmailLabelsDTO emailLabelsDTO) {
        // Kiểm tra xem label_name đã tồn tại chưa (vì nhãn là chung cho tất cả user)
        if (emailLabelsRepository.findAll().stream()
                .anyMatch(label -> label.getLabelName().equalsIgnoreCase(emailLabelsDTO.getLabelName()))) {
            throw new RuntimeException("Label name already exists: " + emailLabelsDTO.getLabelName());
        }

        EmailLabels label = new EmailLabels();
        label.setLabelName(emailLabelsDTO.getLabelName());
        label.setCreatedAt(LocalDateTime.now());

        EmailLabels savedLabel = emailLabelsRepository.save(label);
        return toDTO(savedLabel);
    }

    @Override
    public void deleteEmailLabel(Integer labelId) {
        emailLabelsRepository.deleteById(labelId);
    }

    @Override
    public EmailLabelsDTO getEmailLabelById(Integer labelId) {
        EmailLabels label = emailLabelsRepository.findById(labelId)
                .orElseThrow(() -> new RuntimeException("Email label not found with ID: " + labelId));
        return toDTO(label);
    }

    @Override
    public Page<EmailLabelsDTO> getAllEmailLabels(Pageable pageable) {
        return emailLabelsRepository.findAll(pageable).map(this::toDTO);
    }

    private EmailLabelsDTO toDTO(EmailLabels label) {
        EmailLabelsDTO dto = new EmailLabelsDTO();
        dto.setLabelId(label.getLabelId());
        dto.setLabelName(label.getLabelName());
        dto.setCreatedAt(label.getCreatedAt() != null ? label.getCreatedAt().toString() : null);
        return dto;
    }
}