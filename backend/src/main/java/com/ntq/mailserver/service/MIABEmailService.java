package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.EmailsDTO;

public interface MIABEmailService {

    /**
     * Đồng bộ email từ MIAB qua IMAP cho một user cụ thể
     * @param email Địa chỉ email của user (ví dụ: quang@titaca.com)
     */
    void syncEmailsFromMIAB(String email);

    /**
     * Gửi email qua MIAB SMTP
     * @param emailId ID của email trong bảng emails
     */
    void sendEmailViaMIAB(Integer emailId);
}