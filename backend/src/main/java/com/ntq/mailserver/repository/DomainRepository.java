package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.Domains;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DomainRepository extends JpaRepository<Domains, Integer> {
    // Tìm kiếm domain theo tên
    Optional<Domains> findByDomainName(String domainName);

    // Kiểm tra domain có tồn tại không
    boolean existsByDomainName(String domainName);
}