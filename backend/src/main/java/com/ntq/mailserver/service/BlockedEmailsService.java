package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.BlockedEmailsDTO;

import java.util.List;

public interface BlockedEmailsService {
    // Thêm email vào danh sách chặn
    BlockedEmailsDTO blockEmail(BlockedEmailsDTO blockedEmailsDTO);

    // Xóa email khỏi danh sách chặn
    void unblockEmail(Integer blockedEmailId);

    // Lấy danh sách email bị chặn của user
    List<BlockedEmailsDTO> getBlockedEmailsByUserId(Integer userId);
}