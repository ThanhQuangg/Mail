package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.EmailLabelMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailLabelMappingRepository extends JpaRepository<EmailLabelMapping, Integer> {
    List<EmailLabelMapping> findByEmailEmailId(Integer emailId);
    List<EmailLabelMapping> findByLabelLabelId(Integer labelId);
    boolean existsByEmailEmailIdAndLabelLabelId(Integer emailId, Integer labelId);
}