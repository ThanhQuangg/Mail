package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.UserSettingsDTO;

public interface UserSettingsService {

    UserSettingsDTO createUserSettings(UserSettingsDTO userSettingsDTO);

    UserSettingsDTO updateUserSettings(UserSettingsDTO userSettingsDTO);

    UserSettingsDTO getUserSettingsById(Integer settingId);

    UserSettingsDTO getUserSettingsByUserId(Integer userId);

    void deleteUserSettings(Integer settingId);
}