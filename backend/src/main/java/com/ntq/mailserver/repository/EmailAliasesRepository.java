package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.EmailAliases;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailAliasesRepository extends JpaRepository<EmailAliases, Integer> {
    // Tìm danh sách alias theo userId với phân trang
    Page<EmailAliases> findByUserUserId(Integer userId, Pageable pageable);

    // Tìm alias theo email
    Optional<EmailAliases> findByAliasEmail(String aliasEmail);

    // Kiểm tra alias đã tồn tại chưa
    boolean existsByAliasEmail(String aliasEmail);

    long countByUserUserId(Integer userId);
}