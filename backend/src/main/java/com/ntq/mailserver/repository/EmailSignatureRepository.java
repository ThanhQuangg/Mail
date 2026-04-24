package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.EmailSignatures;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailSignatureRepository extends JpaRepository<EmailSignatures, Long> {
    List<EmailSignatures> findByUserId(Integer userId);
}