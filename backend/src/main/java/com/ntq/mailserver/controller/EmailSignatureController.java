package com.ntq.mailserver.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntq.mailserver.dto.EmailSignatureDTO;
import com.ntq.mailserver.service.EmailSignatureService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/signatures")
@CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class EmailSignatureController {

    @Autowired
    private EmailSignatureService emailSignatureService;

    @GetMapping
    public ResponseEntity<List<EmailSignatureDTO>> getSignatures() {
        try {
            List<EmailSignatureDTO> signatures = emailSignatureService.getMySignatures();
            return ResponseEntity.ok(signatures);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<?> createSignature(
            @RequestBody EmailSignatureDTO signatureDTO) {
        try {
            EmailSignatureDTO createdSignature = emailSignatureService.createSignature(signatureDTO);
            return ResponseEntity.ok(createdSignature);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("An unexpected error occurred: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSignature(
            @PathVariable Long id,
            @RequestBody EmailSignatureDTO signatureDTO) {
        try {
            EmailSignatureDTO updatedSignature = emailSignatureService.updateSignature(id, signatureDTO);
            return ResponseEntity.ok(updatedSignature);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("An unexpected error occurred: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSignature(@PathVariable Long id) {
        try {
            emailSignatureService.deleteSignature(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @GetMapping("/user/{userId}")
//    public ResponseEntity<List<EmailSignatureDTO>> getSignaturesByUser(@PathVariable Integer userId) {
//        List<EmailSignatureDTO> signatures = emailSignatureService.getSignaturesByUser(userId);
//        return ResponseEntity.ok(signatures);
//    }

    @GetMapping("/{signatureId}")
    public ResponseEntity<EmailSignatureDTO> getSignatureById(@PathVariable Long signatureId) {
        EmailSignatureDTO signature = emailSignatureService.getSignatureById(signatureId);
        if (signature == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(signature);
    }

    @PostMapping(value = "/create", consumes = {"multipart/form-data"})
    public ResponseEntity<EmailSignatureDTO> createSignature(
            HttpServletRequest request,
            // ❌ BỎ @RequestPart("userId") String userIdStr,
            @RequestPart("signature") String signatureJson,
            @RequestPart(value = "signatureImage", required = false) MultipartFile signatureImage) {
        try {
            System.out.println("Received Content-Type: " + request.getContentType());

            // Parse JSON thủ công
            ObjectMapper objectMapper = new ObjectMapper();
            EmailSignatureDTO signatureDTO = objectMapper.readValue(signatureJson, EmailSignatureDTO.class);
            System.out.println("Received signature: " + signatureDTO);

            if (signatureImage != null) {
                System.out.println("Received signatureImage: " + signatureImage.getOriginalFilename());
                signatureDTO.setSignatureImage(signatureImage);
            }

            // 🔥 Service sẽ tự lấy userId từ token
            EmailSignatureDTO createdSignature = emailSignatureService.createSignature(signatureDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdSignature);
        } catch (JsonProcessingException e) {
            System.err.println("Invalid JSON format in signature: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (Exception e) {
            System.err.println("Error processing request: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping(value = "/update/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<EmailSignatureDTO> updateSignature(
            @PathVariable Long id,
            @RequestPart("signature") EmailSignatureDTO signatureDTO,
            @RequestPart(value = "signatureImage", required = false) MultipartFile signatureImage) {
        signatureDTO.setId(id);
        if (signatureImage != null) {
            signatureDTO.setSignatureImage(signatureImage);
        }
        EmailSignatureDTO updatedSignature = emailSignatureService.updateSignature(id, signatureDTO);
        return ResponseEntity.ok(updatedSignature);
    }

//    @DeleteMapping("/delete/{id}")
//    public ResponseEntity<Void> deleteSignature(@PathVariable Long id) {
//        emailSignatureService.deleteSignature(id);
//        return ResponseEntity.ok().build();
//    }
}