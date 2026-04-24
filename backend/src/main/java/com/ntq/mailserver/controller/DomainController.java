package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.DomainsDTO;
import com.ntq.mailserver.service.DomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/domains")
public class DomainController {

    @Autowired
    private DomainService domainsService;

    // Thêm domain mới
    @PostMapping
    public ResponseEntity<DomainsDTO> createDomain(@Valid @RequestBody DomainsDTO domainsDTO) {
        DomainsDTO createdDomain = domainsService.createDomain(domainsDTO);
        return new ResponseEntity<>(createdDomain, HttpStatus.CREATED);
    }

    // Xóa domain
    @DeleteMapping("/{domainId}")
    public ResponseEntity<Void> deleteDomain(@PathVariable Integer domainId) {
        domainsService.deleteDomain(domainId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // Lấy tất cả domain
    @GetMapping
    public ResponseEntity<List<DomainsDTO>> getAllDomains() {
        List<DomainsDTO> domains = domainsService.getAllDomains();
        return new ResponseEntity<>(domains, HttpStatus.OK);
    }

    // Lấy domain theo ID
    @GetMapping("/{domainId}")
    public ResponseEntity<DomainsDTO> getDomainById(@PathVariable Integer domainId) {
        DomainsDTO domain = domainsService.getDomainById(domainId);
        return new ResponseEntity<>(domain, HttpStatus.OK);
    }

    // Xử lý ngoại lệ
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationException(MethodArgumentNotValidException ex) {
        FieldError error = ex.getBindingResult().getFieldError();
        String errorMessage = error != null ? error.getDefaultMessage() : "Validation failed";
        return new ResponseEntity<>(errorMessage, HttpStatus.BAD_REQUEST);
    }
}