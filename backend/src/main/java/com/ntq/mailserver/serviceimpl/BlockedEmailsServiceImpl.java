package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.BlockedEmailsDTO;
import com.ntq.mailserver.dto.UsersDTO;
import com.ntq.mailserver.entity.BlockedEmails;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.BlockedEmailsRepository;
import com.ntq.mailserver.repository.UserRepository; // Giả sử bạn đã có repository này
import com.ntq.mailserver.service.BlockedEmailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BlockedEmailsServiceImpl implements BlockedEmailsService {

    @Autowired
    private BlockedEmailsRepository blockedEmailsRepository;

    @Autowired
    private UserRepository usersRepository;

    @Override
    public BlockedEmailsDTO blockEmail(BlockedEmailsDTO blockedEmailsDTO) {
        // Kiểm tra user có tồn tại không
        Users user = usersRepository.findById(blockedEmailsDTO.getUser().getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + blockedEmailsDTO.getUser().getUserId()));

        // Kiểm tra email đã bị chặn chưa
        if (blockedEmailsRepository.existsByUserUserIdAndBlockedEmail(user.getUserId(), blockedEmailsDTO.getBlockedEmail())) {
            throw new RuntimeException("Email is already blocked by this user");
        }

        // Chuyển DTO thành entity
        BlockedEmails blockedEmail = new BlockedEmails();
        blockedEmail.setUser(user);
        blockedEmail.setBlockedEmail(blockedEmailsDTO.getBlockedEmail());
        blockedEmail.setCreatedAt(LocalDateTime.now());

        // Lưu vào database
        BlockedEmails savedBlockedEmail = blockedEmailsRepository.save(blockedEmail);

        // Chuyển entity thành DTO để trả về
        return toDTO(savedBlockedEmail);
    }

    @Override
    public void unblockEmail(Integer blockedEmailId) {
        // Kiểm tra email bị chặn có tồn tại không
        BlockedEmails blockedEmail = blockedEmailsRepository.findById(blockedEmailId)
                .orElseThrow(() -> new RuntimeException("Blocked email not found with ID: " + blockedEmailId));

        // Xóa bản ghi
        blockedEmailsRepository.delete(blockedEmail);
    }

    @Override
    public List<BlockedEmailsDTO> getBlockedEmailsByUserId(Integer userId) {
        // Kiểm tra user có tồn tại không
        if (!usersRepository.existsById(userId)) {
            throw new RuntimeException("User not found with ID: " + userId);
        }

        // Lấy danh sách và chuyển thành DTO
        return blockedEmailsRepository.findByUserUserId(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Phương thức ánh xạ entity sang DTO
    private BlockedEmailsDTO toDTO(BlockedEmails blockedEmail) {
        BlockedEmailsDTO dto = new BlockedEmailsDTO();
        dto.setId(blockedEmail.getId());
        dto.setUser(new UsersDTO()); // Giả sử UsersDTO đã có constructor hoặc setter phù hợp
        dto.getUser().setUserId(blockedEmail.getUser().getUserId());
        dto.setBlockedEmail(blockedEmail.getBlockedEmail());
        dto.setCreatedAt(blockedEmail.getCreatedAt().toString());
        return dto;
    }
}