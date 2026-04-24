package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.StorageUsageDTO;
import com.ntq.mailserver.service.StorageUsageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/storage-usage")
public class StorageUsageController {

    private final StorageUsageService storageUsageService;

    @Autowired
    public StorageUsageController(StorageUsageService storageUsageService) {
        this.storageUsageService = storageUsageService;
    }

    @PostMapping
    public ResponseEntity<StorageUsageDTO> createStorageUsage(@Valid @RequestBody StorageUsageDTO storageUsageDTO) {
        StorageUsageDTO result = storageUsageService.createStorageUsage(storageUsageDTO);
        return ResponseEntity.ok(result);
    }

    @PutMapping
    public ResponseEntity<StorageUsageDTO> updateStorageUsage(@Valid @RequestBody StorageUsageDTO storageUsageDTO) {
        StorageUsageDTO result = storageUsageService.updateStorageUsage(storageUsageDTO);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<StorageUsageDTO> getStorageUsageByUserId(@PathVariable Integer userId) {
        StorageUsageDTO result = storageUsageService.getStorageUsageByUserId(userId);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStorageUsage(@PathVariable Integer id) {
        storageUsageService.deleteStorageUsage(id);
        return ResponseEntity.noContent().build();
    }
}
