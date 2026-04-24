package com.ntq.mailserver.serviceimpl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ntq.mailserver.dto.EmailSignatureDTO;
import com.ntq.mailserver.entity.EmailSignatures;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.EmailSignatureRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.EmailSignatureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EmailSignatureServiceImpl implements EmailSignatureService {

    @Autowired
    private EmailSignatureRepository signatureRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public List<EmailSignatureDTO> getMySignatures() {
        Integer userId = getCurrentUserId(); // 🔥 lấy từ token

        List<EmailSignatures> signatures =
                signatureRepository.findByUserId(userId);

        return signatures.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private Integer getCurrentUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthenticated");
        }

        String refId = (String) authentication.getPrincipal();

        Users user = userRepository.findByRefId(refId)
                .orElseThrow(() -> new RuntimeException(
                        "User not found with refId: " + refId
                ));

        return user.getUserId();
    }

    @Override
    public EmailSignatureDTO createSignature(EmailSignatureDTO signatureDTO) {
        Integer userId = getCurrentUserId();

        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        EmailSignatures signature = toEntity(signatureDTO);
        signature.setUserId(userId);
        signature.setCreatedAt(LocalDateTime.now());
        signature.setUpdatedAt(LocalDateTime.now());

        // Upload ảnh nếu có
        if (signatureDTO.getSignatureImage() != null && !signatureDTO.getSignatureImage().isEmpty()) {
            try {
                Map uploadResult = cloudinary.uploader().upload(signatureDTO.getSignatureImage().getBytes(), ObjectUtils.asMap(
                        "resource_type", "auto"
                ));
                String imageUrl = (String) uploadResult.get("url");
                signature.setSignatureImageUrl(imageUrl);
                System.out.println("Uploaded signature image to Cloudinary: " + imageUrl);
            } catch (Exception e) {
                throw new RuntimeException("Error uploading signature image to Cloudinary: " + e.getMessage());
            }
        }
        EmailSignatures savedSignature = signatureRepository.save(signature);
        return toDTO(savedSignature);
    }

    @Override
    public EmailSignatureDTO updateSignature(Long id, EmailSignatureDTO updatedSignatureDTO) {
        EmailSignatures signature = signatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Signature not found with ID: " + id));

        signature.setSignatureName(updatedSignatureDTO.getSignatureName());
        signature.setSignatureContent(updatedSignatureDTO.getSignatureContent());
        signature.setUpdatedAt(LocalDateTime.now());

        // Upload ảnh mới nếu có
        if (updatedSignatureDTO.getSignatureImage() != null && !updatedSignatureDTO.getSignatureImage().isEmpty()) {
            try {
                Map uploadResult = cloudinary.uploader().upload(updatedSignatureDTO.getSignatureImage().getBytes(), ObjectUtils.asMap(
                        "resource_type", "auto"
                ));
                String imageUrl = (String) uploadResult.get("url");
                signature.setSignatureImageUrl(imageUrl);
                System.out.println("Updated signature image on Cloudinary: " + imageUrl);
            } catch (Exception e) {
                throw new RuntimeException("Error uploading signature image to Cloudinary: " + e.getMessage());
            }
        } else if (updatedSignatureDTO.getSignatureImageUrl() != null) {
            signature.setSignatureImageUrl(updatedSignatureDTO.getSignatureImageUrl());
        }

        EmailSignatures updatedSignature = signatureRepository.save(signature);
        return toDTO(updatedSignature);
    }

    @Override
    public void deleteSignature(Long id) {
        EmailSignatures signature = signatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Signature not found with ID: " + id));
        signatureRepository.delete(signature);
    }

    @Override
    public EmailSignatureDTO getSignatureById(Long signatureId) {
        if (signatureId == null) {
            return null;
        }

        EmailSignatures signature = signatureRepository.findById(signatureId)
                .orElse(null);

        return signature != null ? toDTO(signature) : null;
    }

    // Chuyển từ entity sang DTO
    private EmailSignatureDTO toDTO(EmailSignatures signature) {
        EmailSignatureDTO dto = new EmailSignatureDTO();
        dto.setId(signature.getId());
        dto.setUserId(signature.getUserId());
        dto.setSignatureName(signature.getSignatureName());
        dto.setSignatureContent(signature.getSignatureContent());
        dto.setSignatureImageUrl(signature.getSignatureImageUrl());
        dto.setCreatedAt(signature.getCreatedAt());
        dto.setUpdatedAt(signature.getUpdatedAt());
        return dto;
    }

    // Chuyển từ DTO sang entity
    private EmailSignatures toEntity(EmailSignatureDTO dto) {
        EmailSignatures signature = new EmailSignatures();
        signature.setId(dto.getId()); // Có thể để null khi tạo mới
        signature.setUserId(dto.getUserId());
        signature.setSignatureName(dto.getSignatureName());
        signature.setSignatureContent(dto.getSignatureContent());
        signature.setSignatureImageUrl(dto.getSignatureImageUrl());
        signature.setCreatedAt(dto.getCreatedAt());
        signature.setUpdatedAt(dto.getUpdatedAt());
        return signature;
    }
}