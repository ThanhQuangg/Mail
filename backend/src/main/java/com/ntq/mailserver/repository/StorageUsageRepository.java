package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.StorageUsage;
import com.ntq.mailserver.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StorageUsageRepository extends JpaRepository<StorageUsage, Integer> {
    // Tìm thông tin lưu trữ của một người dùng
    @Query("SELECT su FROM StorageUsage su JOIN su.user u WHERE u.userId = :userId")
    Optional<StorageUsage> findByUserUserId(Integer userId);
}