package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.EmailLabelsDTO;
import com.ntq.mailserver.service.EmailLabelsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email-labels")
public class EmailLabelsController {

    @Autowired
    private EmailLabelsService emailLabelsService;

    @PostMapping
    public ResponseEntity<EmailLabelsDTO> createEmailLabel(@Valid @RequestBody EmailLabelsDTO emailLabelsDTO) {
        EmailLabelsDTO createdLabel = emailLabelsService.createEmailLabel(emailLabelsDTO);
        return new ResponseEntity<>(createdLabel, HttpStatus.CREATED);
    }

    @DeleteMapping("/{labelId}")
    public ResponseEntity<Void> deleteEmailLabel(@PathVariable Integer labelId) {
        emailLabelsService.deleteEmailLabel(labelId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{labelId}")
    public ResponseEntity<EmailLabelsDTO> getEmailLabelById(@PathVariable Integer labelId) {
        EmailLabelsDTO label = emailLabelsService.getEmailLabelById(labelId);
        return new ResponseEntity<>(label, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<EmailLabelsDTO>> getAllEmailLabels(Pageable pageable) {
        Page<EmailLabelsDTO> labels = emailLabelsService.getAllEmailLabels(pageable);
        return new ResponseEntity<>(labels, HttpStatus.OK);
    }
}