package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.RecipientTypesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RecipientTypesService {
    RecipientTypesDTO createRecipientType(RecipientTypesDTO recipientTypesDTO);
    void deleteRecipientType(Integer id);
    RecipientTypesDTO getRecipientTypeById(Integer id);
    Page<RecipientTypesDTO> getAllRecipientTypes(Pageable pageable);
}