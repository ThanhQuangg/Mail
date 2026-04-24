package com.ntq.mailserver.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "user_settings")
public class UserSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "setting_id")
    private Integer settingId;

    //    @Column(name = "user_id")
    //    private Integer userId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Column(name = "signature")
    private String signature;

    @Column(name = "dark_mode", nullable = false)
    private Boolean darkMode = false;

    @Column(name = "language")
    private String language;

    @Column(name = "font")
    private String font;

    @Column(name = "font_color")
    private String fontColor;

    @Column(name = "two_factor_auth", nullable = false)
    private Boolean twoFactorAuth = false;

    @Column(name = "offline_mode", nullable = false)
    private Boolean offlineMode = false;

    @Column(name = "backup_email")
    private String backupEmail;

    @Column(name = "timezone")
    private String timezone;

    public Integer getSettingId() {
        return this.settingId;
    }

    public void setSettingId(Integer settingId) {
        this.settingId = settingId;
    }


    public String getSignature() {
        return this.signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public Boolean getDarkMode() {
        return this.darkMode;
    }

    public void setDarkMode(Boolean darkMode) {
        this.darkMode = darkMode;
    }

    public String getLanguage() {
        return this.language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getFont() {
        return this.font;
    }

    public void setFont(String font) {
        this.font = font;
    }

    public String getFontColor() {
        return this.fontColor;
    }

    public void setFontColor(String fontColor) {
        this.fontColor = fontColor;
    }

    public Boolean getTwoFactorAuth() {
        return this.twoFactorAuth;
    }

    public void setTwoFactorAuth(Boolean twoFactorAuth) {
        this.twoFactorAuth = twoFactorAuth;
    }

    public Boolean getOfflineMode() {
        return this.offlineMode;
    }

    public void setOfflineMode(Boolean offlineMode) {
        this.offlineMode = offlineMode;
    }

    public String getBackupEmail() {
        return this.backupEmail;
    }

    public void setBackupEmail(String backupEmail) {
        this.backupEmail = backupEmail;
    }

    public String getTimezone() {
        return this.timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }
}
