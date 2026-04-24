package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.RecipientTypesDTO;
import com.ntq.mailserver.entity.RecipientTypes;
import com.ntq.mailserver.repository.RecipientTypesRepository;
import com.ntq.mailserver.service.RecipientTypesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class RecipientTypesServiceImpl implements RecipientTypesService {

    @Autowired
    private RecipientTypesRepository recipientTypesRepository;

    @Override
    public RecipientTypesDTO createRecipientType(RecipientTypesDTO recipientTypesDTO) {
        if (recipientTypesRepository.existsByTypeName(recipientTypesDTO.getTypeName())) {
            throw new RuntimeException("Recipient type already exists: " + recipientTypesDTO.getTypeName());
        }

        RecipientTypes recipientType = new RecipientTypes();
        recipientType.setTypeName(recipientTypesDTO.getTypeName());

        RecipientTypes savedRecipientType = recipientTypesRepository.save(recipientType);
        return toDTO(savedRecipientType);
    }

    @Override
    public void deleteRecipientType(Integer id) {
        recipientTypesRepository.deleteById(id);
    }

    @Override
    public RecipientTypesDTO getRecipientTypeById(Integer id) {
        RecipientTypes recipientType = recipientTypesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipient type not found with ID: " + id));
        return toDTO(recipientType);
    }

    @Override
    public Page<RecipientTypesDTO> getAllRecipientTypes(Pageable pageable) {
        return recipientTypesRepository.findAll(pageable).map(this::toDTO);
    }

    private RecipientTypesDTO toDTO(RecipientTypes recipientType) {
        RecipientTypesDTO dto = new RecipientTypesDTO();
        dto.setId(recipientType.getId());
        dto.setTypeName(recipientType.getTypeName());
        return dto;
    }
}