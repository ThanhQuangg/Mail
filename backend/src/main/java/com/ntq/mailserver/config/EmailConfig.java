//package com.ntq.mailserver.config;
//
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.context.annotation.Configuration;
//import jakarta.annotation.PostConstruct;
//
//@Configuration
//@ConfigurationProperties(prefix = "email")a
//public class EmailConfig {
//    private String imapHost;
//    private String imapPort;
//    private String imapUsername;
//    private String imapPassword;
//    private boolean imapSslEnabled;
//    private boolean smtpStartTlsEnabled = true;
//    private String smtpHost;
//    private String smtpPort;
////    private String smtpUsername;
////    private String smtpPassword;
//
////    @PostConstruct
////    public void validateConfig() {
////        if (imapHost == null || imapPort == null || imapUsername == null || imapPassword == null) {
////            throw new IllegalStateException("IMAP configuration is incomplete: host=" + imapHost +
////                    ", port=" + imapPort + ", username=" + imapUsername);
////        }
////        if (smtpHost == null || smtpPort == null || smtpUsername == null || smtpPassword == null) {
////            throw new IllegalStateException("SMTP configuration is incomplete: host=" + smtpHost +
////                    ", port=" + smtpPort + ", username=" + smtpUsername);
////        }
////    }
//
//    @PostConstruct
//    public void validateConfig() {
//        if (imapHost == null || imapPort == null) {
//            throw new IllegalStateException("IMAP host/port chưa được cấu hình");
//        }
//        if (smtpHost == null || smtpPort == null) {
//            throw new IllegalStateException("SMTP host/port chưa được cấu hình");
//        }
//    }
//
//    // Getters và Setters
//    public String getImapHost() { return imapHost; }
//    public void setImapHost(String imapHost) { this.imapHost = imapHost; }
//    public String getImapPort() { return imapPort; }
//    public void setImapPort(String imapPort) { this.imapPort = imapPort; }
//    public String getImapUsername() { return imapUsername; }
//    public void setImapUsername(String imapUsername) { this.imapUsername = imapUsername; }
//    public String getImapPassword() { return imapPassword; }
//    public void setImapPassword(String imapPassword) { this.imapPassword = imapPassword; }
//    public boolean isImapSslEnabled() { return imapSslEnabled; }
//    public void setImapSslEnabled(boolean imapSslEnabled) { this.imapSslEnabled = imapSslEnabled; }
//    public String getSmtpHost() { return smtpHost; }
//    public void setSmtpHost(String smtpHost) { this.smtpHost = smtpHost; }
//    public String getSmtpPort() { return smtpPort; }
//    public void setSmtpPort(String smtpPort) { this.smtpPort = smtpPort; }
////    public String getSmtpUsername() { return smtpUsername; }
////    public void setSmtpUsername(String smtpUsername) { this.smtpUsername = smtpUsername; }
////    public String getSmtpPassword() { return smtpPassword; }
////    public void setSmtpPassword(String smtpPassword) { this.smtpPassword = smtpPassword; }
//
//
//    public boolean isSmtpStartTlsEnabled() {
//        return smtpStartTlsEnabled;
//    }
//
//    public void setSmtpStartTlsEnabled(boolean smtpStartTlsEnabled) {
//        this.smtpStartTlsEnabled = smtpStartTlsEnabled;
//    }
//}