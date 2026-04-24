package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.StorageUsageDTO;

public interface StorageUsageService {

    StorageUsageDTO createStorageUsage(StorageUsageDTO storageUsageDTO);

    StorageUsageDTO updateStorageUsage(StorageUsageDTO storageUsageDTO);

    StorageUsageDTO getStorageUsageByUserId(Integer userId);

    void deleteStorageUsage(Integer id);
}