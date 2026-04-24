package com.ntq.mailserver.serviceimpl;

import com.ntq.mailserver.dto.StorageUsageDTO;
import com.ntq.mailserver.entity.StorageUsage;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.repository.StorageUsageRepository;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.StorageUsageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StorageUsageServiceImpl implements StorageUsageService {

    private final StorageUsageRepository storageUsageRepository;
    private final UserRepository userRepository;

    @Autowired
    public StorageUsageServiceImpl(StorageUsageRepository storageUsageRepository,
                                   UserRepository userRepository) {
        this.storageUsageRepository = storageUsageRepository;
        this.userRepository = userRepository;
    }

    @Override
    public StorageUsageDTO createStorageUsage(StorageUsageDTO storageUsageDTO) {
        // Kiểm tra xem user_id có tồn tại không
        Users user = userRepository.findById(storageUsageDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + storageUsageDTO.getUserId()));

        // Kiểm tra xem user đã có StorageUsage chưa
        if (storageUsageRepository.findByUserUserId(storageUsageDTO.getUserId()).isPresent()) {
            throw new RuntimeException("Storage usage already exists for user ID: " + storageUsageDTO.getUserId());
        }

        // Tạo StorageUsage entity
        StorageUsage storageUsage = new StorageUsage();
        storageUsage.setUserId(user);
        storageUsage.setUsedSpace(storageUsageDTO.getUsedStorage());
        storageUsage.setAllocatedSpace(storageUsageDTO.getTotalStorage());
        storageUsage.setEmailCount(storageUsageDTO.getEmailCount());

        // Lưu vào database
        storageUsage = storageUsageRepository.save(storageUsage);

        // Chuyển thành DTO
        StorageUsageDTO result = new StorageUsageDTO();
        result.setUsageId(storageUsage.getId());
        result.setUserId(storageUsage.getUserId().getUserId());
        result.setUsedStorage(storageUsage.getUsedSpace());
        result.setTotalStorage(storageUsage.getAllocatedSpace());
        result.setEmailCount(storageUsage.getEmailCount());
        return result;
    }

    @Override
    public StorageUsageDTO updateStorageUsage(StorageUsageDTO storageUsageDTO) {
        // Tìm bản ghi StorageUsage
        StorageUsage storageUsage = storageUsageRepository.findById(storageUsageDTO.getUsageId())
                .orElseThrow(() -> new RuntimeException("Storage usage not found with ID: " + storageUsageDTO.getUsageId()));

        // Kiểm tra user_id có hợp lệ không
        if (!storageUsage.getUserId().getUserId().equals(storageUsageDTO.getUserId())) {
            throw new RuntimeException("User ID cannot be changed");
        }

        // Cập nhật thông tin
        storageUsage.setUsedSpace(storageUsageDTO.getUsedStorage());
        storageUsage.setAllocatedSpace(storageUsageDTO.getTotalStorage());
        storageUsage.setEmailCount(storageUsageDTO.getEmailCount());

        // Lưu lại
        storageUsage = storageUsageRepository.save(storageUsage);

        // Chuyển thành DTO
        StorageUsageDTO result = new StorageUsageDTO();
        result.setUsageId(storageUsage.getId());
        result.setUserId(storageUsage.getUserId().getUserId());
        result.setUsedStorage(storageUsage.getUsedSpace());
        result.setTotalStorage(storageUsage.getAllocatedSpace());
        result.setEmailCount(storageUsage.getEmailCount());
        return result;
    }

    @Override
    public StorageUsageDTO getStorageUsageByUserId(Integer userId) {
        StorageUsage storageUsage = storageUsageRepository.findByUserUserId(userId)
                .orElseThrow(() -> new RuntimeException("Storage usage not found for user ID: " + userId));

        StorageUsageDTO result = new StorageUsageDTO();
        result.setUsageId(storageUsage.getId());
        result.setUserId(storageUsage.getUserId().getUserId());
        result.setUsedStorage(storageUsage.getUsedSpace());
        result.setTotalStorage(storageUsage.getAllocatedSpace());
        result.setEmailCount(storageUsage.getEmailCount());
        return result;
    }

    @Override
    public void deleteStorageUsage(Integer id) {
        if (!storageUsageRepository.existsById(id)) {
            throw new RuntimeException("Storage usage not found with ID: " + id);
        }
        storageUsageRepository.deleteById(id);
    }
}
