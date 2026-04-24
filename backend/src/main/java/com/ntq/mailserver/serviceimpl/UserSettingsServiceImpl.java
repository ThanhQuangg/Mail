package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.UserSettingsDTO;
import com.ntq.mailserver.entity.UserSettings;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.repository.UserSettingsRepository;
import com.ntq.mailserver.service.UserSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserSettingsServiceImpl implements UserSettingsService {

    private final UserSettingsRepository userSettingsRepository;
    private final UserRepository userRepository;

    @Autowired
    public UserSettingsServiceImpl(UserSettingsRepository userSettingsRepository, UserRepository userRepository) {
        this.userSettingsRepository = userSettingsRepository;
        this.userRepository = userRepository;
    }

    @Override
    public UserSettingsDTO createUserSettings(UserSettingsDTO userSettingsDTO) {
        // Kiểm tra xem user đã có thiết lập chưa
        if (userSettingsRepository.findByUserId(userSettingsDTO.getUserId()).isPresent()) {
            throw new RuntimeException("User settings already exist for user ID: " + userSettingsDTO.getUserId());
        }

        // Tìm user
        Users user = userRepository.findById(userSettingsDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userSettingsDTO.getUserId()));

        // Tạo UserSettings entity
        UserSettings userSettings = new UserSettings();
        userSettings.setUser(user);
        userSettings.setSignature(userSettingsDTO.getSignature());
        userSettings.setDarkMode(userSettingsDTO.getDarkMode() != null ? userSettingsDTO.getDarkMode() : false);
        userSettings.setLanguage(userSettingsDTO.getLanguage());
        userSettings.setFont(userSettingsDTO.getFont());
        userSettings.setFontColor(userSettingsDTO.getFontColor());
        userSettings.setTwoFactorAuth(userSettingsDTO.getTwoFactorAuth() != null ? userSettingsDTO.getTwoFactorAuth() : false);
        userSettings.setOfflineMode(userSettingsDTO.getOfflineMode() != null ? userSettingsDTO.getOfflineMode() : false);
        userSettings.setBackupEmail(userSettingsDTO.getBackupEmail());
        userSettings.setTimezone(userSettingsDTO.getTimezone());

        // Lưu vào database
        userSettings = userSettingsRepository.save(userSettings);

        // Chuyển thành DTO
        return mapToDTO(userSettings);
    }

    @Override
    public UserSettingsDTO updateUserSettings(UserSettingsDTO userSettingsDTO) {
        // Tìm bản ghi
        UserSettings userSettings = userSettingsRepository.findById(userSettingsDTO.getSettingId())
                .orElseThrow(() -> new RuntimeException("User settings not found with ID: " + userSettingsDTO.getSettingId()));

        // Cập nhật thông tin
        userSettings.setSignature(userSettingsDTO.getSignature());
        userSettings.setDarkMode(userSettingsDTO.getDarkMode() != null ? userSettingsDTO.getDarkMode() : userSettings.getDarkMode());
        userSettings.setLanguage(userSettingsDTO.getLanguage());
        userSettings.setFont(userSettingsDTO.getFont());
        userSettings.setFontColor(userSettingsDTO.getFontColor());
        userSettings.setTwoFactorAuth(userSettingsDTO.getTwoFactorAuth() != null ? userSettingsDTO.getTwoFactorAuth() : userSettings.getTwoFactorAuth());
        userSettings.setOfflineMode(userSettingsDTO.getOfflineMode() != null ? userSettingsDTO.getOfflineMode() : userSettings.getOfflineMode());
        userSettings.setBackupEmail(userSettingsDTO.getBackupEmail());
        userSettings.setTimezone(userSettingsDTO.getTimezone());

        // Lưu lại
        userSettings = userSettingsRepository.save(userSettings);

        return mapToDTO(userSettings);
    }

    @Override
    public UserSettingsDTO getUserSettingsById(Integer settingId) {
        UserSettings userSettings = userSettingsRepository.findById(settingId)
                .orElseThrow(() -> new RuntimeException("User settings not found with ID: " + settingId));
        return mapToDTO(userSettings);
    }

    @Override
    public UserSettingsDTO getUserSettingsByUserId(Integer userId) {
        UserSettings userSettings = userSettingsRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User settings not found for user ID: " + userId));
        return mapToDTO(userSettings);
    }

    @Override
    public void deleteUserSettings(Integer settingId) {
        if (!userSettingsRepository.existsById(settingId)) {
            throw new RuntimeException("User settings not found with ID: " + settingId);
        }
        userSettingsRepository.deleteById(settingId);
    }

    private UserSettingsDTO mapToDTO(UserSettings userSettings) {
        UserSettingsDTO dto = new UserSettingsDTO();
        dto.setSettingId(userSettings.getSettingId());
        dto.setUserId(userSettings.getUser().getUserId());
        dto.setUsername(userSettings.getUser().getUsername());
        dto.setSignature(userSettings.getSignature());
        dto.setDarkMode(userSettings.getDarkMode());
        dto.setLanguage(userSettings.getLanguage());
        dto.setFont(userSettings.getFont());
        dto.setFontColor(userSettings.getFontColor());
        dto.setTwoFactorAuth(userSettings.getTwoFactorAuth());
        dto.setOfflineMode(userSettings.getOfflineMode());
        dto.setBackupEmail(userSettings.getBackupEmail());
        dto.setTimezone(userSettings.getTimezone());
        return dto;
    }
}