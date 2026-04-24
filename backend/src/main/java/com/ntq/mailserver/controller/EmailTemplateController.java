package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.EmailTemplateDTO;
import com.ntq.mailserver.service.EmailTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/email-templates")
@CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class EmailTemplateController {

    @Autowired
    private EmailTemplateService emailTemplateService;

    @GetMapping
    public ResponseEntity<List<EmailTemplateDTO>> getAllTemplates() {
        List<EmailTemplateDTO> templates = emailTemplateService.getAllTemplates();
        return ResponseEntity.ok(templates);
    }

    @GetMapping("/{templateId}")
    public ResponseEntity<EmailTemplateDTO> getTemplateById(@PathVariable Integer templateId) {
        EmailTemplateDTO template = emailTemplateService.getTemplateById(templateId);
        return ResponseEntity.ok(template);
    }

    @PostMapping
    public ResponseEntity<EmailTemplateDTO> createTemplate(@RequestBody EmailTemplateDTO templateDTO) {
        EmailTemplateDTO createdTemplate = emailTemplateService.createTemplate(templateDTO);
        return new ResponseEntity<>(createdTemplate, HttpStatus.CREATED);
    }

    @PutMapping("/{templateId}")
    public ResponseEntity<EmailTemplateDTO> updateTemplate(
            @PathVariable Integer templateId,
            @RequestBody EmailTemplateDTO templateDTO) {
        EmailTemplateDTO updatedTemplate = emailTemplateService.updateTemplate(templateId, templateDTO);
        return ResponseEntity.ok(updatedTemplate);
    }

    @DeleteMapping("/{templateId}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Integer templateId) {
        emailTemplateService.deleteTemplate(templateId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}