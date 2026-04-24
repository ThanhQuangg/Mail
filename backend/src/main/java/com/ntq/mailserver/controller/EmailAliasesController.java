//package com.ntq.mailserver.controller;
//
//import com.ntq.mailserver.dto.EmailAliasesDTO;
//import com.ntq.mailserver.service.EmailAliasesService;
//import jakarta.validation.Valid;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/email-aliases")
//public class EmailAliasesController {
//
//    @Autowired
//    private EmailAliasesService emailAliasesService;
//
//    @PostMapping
//    public ResponseEntity<EmailAliasesDTO> createEmailAlias(@Valid @RequestBody EmailAliasesDTO emailAliasesDTO) {
//        EmailAliasesDTO createdAlias = emailAliasesService.createEmailAlias(emailAliasesDTO);
//        return new ResponseEntity<>(createdAlias, HttpStatus.CREATED);
//    }
//
//    @PostMapping("/add-to-contacts")
//    public ResponseEntity<EmailAliasesDTO> addToContacts(@RequestBody EmailAliasesDTO emailAliasesDTO) {
//        EmailAliasesDTO createdAlias = emailAliasesService.addToContacts(emailAliasesDTO);
//        return new ResponseEntity<>(createdAlias, HttpStatus.CREATED);
//    }
//
//    @PostMapping("/add-to-senders")
//    public ResponseEntity<EmailAliasesDTO> addToSenders(@RequestBody EmailAliasesDTO emailAliasesDTO) {
//        EmailAliasesDTO createdAlias = emailAliasesService.addToSenders(emailAliasesDTO);
//        return new ResponseEntity<>(createdAlias, HttpStatus.CREATED);
//    }
//
//    @DeleteMapping("/{aliasId}")
//    public ResponseEntity<Void> deleteEmailAlias(@PathVariable Integer aliasId) {
//        emailAliasesService.deleteEmailAlias(aliasId);
//        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
//    }
//
//    @GetMapping("/user/{userId}")
//    public ResponseEntity<Page<EmailAliasesDTO>> getEmailAliasesByUserId(
//            @PathVariable Integer userId, Pageable pageable) {
//        Page<EmailAliasesDTO> aliases = emailAliasesService.getEmailAliasesByUserId(userId, pageable);
//        return new ResponseEntity<>(aliases, HttpStatus.OK);
//    }
//
//    @GetMapping
//    public ResponseEntity<Page<EmailAliasesDTO>> getAllEmailAliases(Pageable pageable) {
//        Page<EmailAliasesDTO> aliases = emailAliasesService.getAllEmailAliases(pageable);
//        return new ResponseEntity<>(aliases, HttpStatus.OK);
//    }
//
//    @PostMapping("/send-test")
//    public ResponseEntity<String> sendTestEmail(
//            @RequestParam String aliasEmail,
//            @RequestParam String toEmail,
//            @RequestParam String subject,
//            @RequestParam String body) {
//        emailAliasesService.sendEmailFromAlias(aliasEmail, toEmail, subject, body);
//        return new ResponseEntity<>("Email sent successfully", HttpStatus.OK);
//    }
//
//    @GetMapping("/sender-verification/{aliasEmail}")
//    public ResponseEntity<String> checkSenderVerification(@PathVariable String aliasEmail) {
//        boolean verified = emailAliasesService.isSenderVerified(aliasEmail);
//        return new ResponseEntity<>("Sender verification status for " + aliasEmail + ": " + (verified ? "Verified" : "Not verified"), HttpStatus.OK);
//    }
//
//    @PostMapping("/receive-only")
//    public ResponseEntity<EmailAliasesDTO> createReceiveOnlyAlias(@Valid @RequestBody EmailAliasesDTO emailAliasesDTO) {
//        emailAliasesDTO.setReceiveOnly(true);
//        emailAliasesDTO.setAddToSenders(false); // Không thêm vào senders
//        EmailAliasesDTO createdAlias = emailAliasesService.createEmailAlias(emailAliasesDTO);
//        return new ResponseEntity<>(createdAlias, HttpStatus.CREATED);
//    }
//}