package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.EmailRecipientsDTO;
import com.ntq.mailserver.service.EmailRecipientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/email-recipients")
public class EmailRecipientsController {

    @Autowired
    private EmailRecipientService emailRecipientsService;

    @PostMapping
    public ResponseEntity<EmailRecipientsDTO> createEmailRecipient(@Valid @RequestBody EmailRecipientsDTO emailRecipientsDTO) {
        EmailRecipientsDTO createdRecipient = emailRecipientsService.createEmailRecipient(emailRecipientsDTO);
        return new ResponseEntity<>(createdRecipient, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmailRecipient(@PathVariable Integer id) {
        emailRecipientsService.deleteEmailRecipient(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmailRecipientsDTO> getEmailRecipientById(@PathVariable Integer id) {
        EmailRecipientsDTO recipient = emailRecipientsService.getEmailRecipientById(id);
        return new ResponseEntity<>(recipient, HttpStatus.OK);
    }

    @GetMapping("/email/{emailId}")
    public ResponseEntity<List<EmailRecipientsDTO>> getEmailRecipientsByEmailId(@PathVariable Integer emailId) {
        List<EmailRecipientsDTO> recipients = emailRecipientsService.getEmailRecipientsByEmailId(emailId);
        return new ResponseEntity<>(recipients, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<EmailRecipientsDTO>> getAllEmailRecipients(Pageable pageable) {
        Page<EmailRecipientsDTO> recipients = emailRecipientsService.getAllEmailRecipients(pageable);
        return new ResponseEntity<>(recipients, HttpStatus.OK);
    }
}