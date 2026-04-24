package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.EmailLabelMappingDTO;
import com.ntq.mailserver.service.EmailLabelMappingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/email-label-mappings")
public class EmailLabelMappingController {

    @Autowired
    private EmailLabelMappingService emailLabelMappingService;

    @PostMapping
    public ResponseEntity<EmailLabelMappingDTO> createEmailLabelMapping(@Valid @RequestBody EmailLabelMappingDTO emailLabelMappingDTO) {
        EmailLabelMappingDTO createdMapping = emailLabelMappingService.createEmailLabelMapping(emailLabelMappingDTO);
        return new ResponseEntity<>(createdMapping, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmailLabelMapping(@PathVariable Integer id) {
        emailLabelMappingService.deleteEmailLabelMapping(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmailLabelMappingDTO> getEmailLabelMappingById(@PathVariable Integer id) {
        EmailLabelMappingDTO mapping = emailLabelMappingService.getEmailLabelMappingById(id);
        return new ResponseEntity<>(mapping, HttpStatus.OK);
    }

    @GetMapping("/email/{emailId}")
    public ResponseEntity<List<EmailLabelMappingDTO>> getEmailLabelMappingsByEmailId(@PathVariable Integer emailId) {
        List<EmailLabelMappingDTO> mappings = emailLabelMappingService.getEmailLabelMappingsByEmailId(emailId);
        return new ResponseEntity<>(mappings, HttpStatus.OK);
    }

    @GetMapping("/label/{labelId}")
    public ResponseEntity<List<EmailLabelMappingDTO>> getEmailLabelMappingsByLabelId(@PathVariable Integer labelId) {
        List<EmailLabelMappingDTO> mappings = emailLabelMappingService.getEmailLabelMappingsByLabelId(labelId);
        return new ResponseEntity<>(mappings, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<EmailLabelMappingDTO>> getAllEmailLabelMappings(Pageable pageable) {
        Page<EmailLabelMappingDTO> mappings = emailLabelMappingService.getAllEmailLabelMappings(pageable);
        return new ResponseEntity<>(mappings, HttpStatus.OK);
    }
}