package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.BlockedEmailsDTO;
import com.ntq.mailserver.service.BlockedEmailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/blocked-emails")
public class BlockedEmailsController {

    @Autowired
    private BlockedEmailsService blockedEmailsService;

    // Thêm email vào danh sách chặn
    @PostMapping
    public ResponseEntity<BlockedEmailsDTO> blockEmail(@Valid @RequestBody BlockedEmailsDTO blockedEmailsDTO) {
        BlockedEmailsDTO blockedEmail = blockedEmailsService.blockEmail(blockedEmailsDTO);
        return new ResponseEntity<>(blockedEmail, HttpStatus.CREATED);
    }

    // Xóa email khỏi danh sách chặn
    @DeleteMapping("/{blockedEmailId}")
    public ResponseEntity<Void> unblockEmail(@PathVariable Integer blockedEmailId) {
        blockedEmailsService.unblockEmail(blockedEmailId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // Lấy danh sách email bị chặn của user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BlockedEmailsDTO>> getBlockedEmailsByUserId(@PathVariable Integer userId) {
        List<BlockedEmailsDTO> blockedEmails = blockedEmailsService.getBlockedEmailsByUserId(userId);
        return new ResponseEntity<>(blockedEmails, HttpStatus.OK);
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