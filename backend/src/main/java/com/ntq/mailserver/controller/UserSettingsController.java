package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.UserSettingsDTO;
import com.ntq.mailserver.service.UserSettingsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-settings")
public class UserSettingsController {

    private final UserSettingsService userSettingsService;

    @Autowired
    public UserSettingsController(UserSettingsService userSettingsService) {
        this.userSettingsService = userSettingsService;
    }

    @PostMapping
    public ResponseEntity<UserSettingsDTO> createUserSettings(@Valid @RequestBody UserSettingsDTO userSettingsDTO) {
        UserSettingsDTO result = userSettingsService.createUserSettings(userSettingsDTO);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserSettingsDTO> updateUserSettings(@Valid @PathVariable Integer id, @RequestBody UserSettingsDTO userSettingsDTO) {
        userSettingsDTO.setSettingId(id);
        UserSettingsDTO result = userSettingsService.updateUserSettings(userSettingsDTO);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserSettingsDTO> getUserSettingsById(@PathVariable Integer id) {
        UserSettingsDTO result = userSettingsService.getUserSettingsById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<UserSettingsDTO> getUserSettingsByUserId(@PathVariable Integer userId) {
        UserSettingsDTO result = userSettingsService.getUserSettingsByUserId(userId);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserSettings(@PathVariable Integer id) {
        userSettingsService.deleteUserSettings(id);
        return ResponseEntity.noContent().build();
    }
}