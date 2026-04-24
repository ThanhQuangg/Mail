package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.EmailLabels;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailLabelsRepository extends JpaRepository<EmailLabels, Integer> {
}