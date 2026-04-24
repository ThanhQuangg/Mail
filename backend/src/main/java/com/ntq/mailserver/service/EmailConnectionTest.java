//package com.ntq.mailserver.service;
//
//import com.ntq.mailserver.config.EmailConfig;
//import com.ntq.mailserver.entity.Users;
//import jakarta.mail.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//
//import java.util.Properties;
//
//@Service
//public class EmailConnectionTest {
//    @Autowired
//    private EmailConfig emailConfig;
//
//    public void testImapConnection() {
//        if (emailConfig.getImapHost() == null || emailConfig.getImapPort() == null ||
//                emailConfig.getImapUsername() == null || emailConfig.getImapPassword() == null) {
//            throw new IllegalStateException("IMAP configuration is incomplete");
//        }
//
//        Properties props = new Properties();
//        props.put("mail.imap.host", emailConfig.getImapHost());
//        props.put("mail.imap.port", emailConfig.getImapPort());
//        props.put("mail.imap.ssl.enable", "true");
//        props.put("mail.imap.auth", "true");
//
//        Session session = Session.getInstance(props, new Authenticator() {
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(emailConfig.getImapUsername(), emailConfig.getImapPassword());
//            }
//        });
//
//        try {
//            Store store = session.getStore("imaps"); // Sử dụng imaps thay vì imap
//            store.connect();
//            System.out.println("IMAP Connection successful to " + emailConfig.getImapHost());
//            store.close();
//        } catch (Exception e) {
//            System.err.println("IMAP Connection failed: " + e.getMessage());
//            throw new RuntimeException("IMAP Connection failed", e);
//        }
//    }
//
//    public void testSmtpConnection() {
//        // Lấy user hiện tại từ Spring Security
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Users currentUser = (Users) authentication.getPrincipal();
//
//        if (emailConfig.getSmtpHost() == null || emailConfig.getSmtpPort() == null ||
//                currentUser.getEmail() == null || currentUser.getSmtpPassword() == null) {
//            throw new IllegalStateException("SMTP configuration is incomplete for user " + currentUser.getUsername());
//        }
//
//        Properties props = new Properties();
//        props.put("mail.smtp.host", emailConfig.getSmtpHost());
//        props.put("mail.smtp.port", emailConfig.getSmtpPort());
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//
//        Session session = Session.getInstance(props, new Authenticator() {
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(currentUser.getEmail(), currentUser.getSmtpPassword());
//            }
//        });
//
//        try {
//            Transport transport = session.getTransport("smtp");
//            transport.connect();
//            System.out.println("✅ SMTP Connection successful for user " + currentUser.getEmail());
//            transport.close();
//        } catch (Exception e) {
//            System.err.println("❌ SMTP Connection failed for user " + currentUser.getEmail() + ": " + e.getMessage());
//            throw new RuntimeException("SMTP Connection failed", e);
//        }
//    }
//
//}