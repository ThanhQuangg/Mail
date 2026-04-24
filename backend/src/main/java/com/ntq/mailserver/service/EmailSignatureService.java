package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailSignatureDTO;
import java.util.List;

public interface EmailSignatureService {
    List<EmailSignatureDTO> getMySignatures();
    EmailSignatureDTO createSignature(EmailSignatureDTO signatureDTO);
    EmailSignatureDTO updateSignature(Long id, EmailSignatureDTO signatureDTO);
    void deleteSignature(Long id);
    EmailSignatureDTO getSignatureById(Long signatureId); // Đổi từ Integer thành Long
}