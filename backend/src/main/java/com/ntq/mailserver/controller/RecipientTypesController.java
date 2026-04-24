package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.RecipientTypesDTO;
import com.ntq.mailserver.service.RecipientTypesService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipient-types")
public class RecipientTypesController {

    @Autowired
    private RecipientTypesService recipientTypesService;

    @PostMapping
    public ResponseEntity<RecipientTypesDTO> createRecipientType(@Valid @RequestBody RecipientTypesDTO recipientTypesDTO) {
        RecipientTypesDTO createdRecipientType = recipientTypesService.createRecipientType(recipientTypesDTO);
        return new ResponseEntity<>(createdRecipientType, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipientType(@PathVariable Integer id) {
        recipientTypesService.deleteRecipientType(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipientTypesDTO> getRecipientTypeById(@PathVariable Integer id) {
        RecipientTypesDTO recipientType = recipientTypesService.getRecipientTypeById(id);
        return new ResponseEntity<>(recipientType, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<RecipientTypesDTO>> getAllRecipientTypes(Pageable pageable) {
        Page<RecipientTypesDTO> recipientTypes = recipientTypesService.getAllRecipientTypes(pageable);
        return new ResponseEntity<>(recipientTypes, HttpStatus.OK);
    }
}