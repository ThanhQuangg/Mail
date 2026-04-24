package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.OfficeManagers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OfficeManagerRepository extends JpaRepository<OfficeManagers, Integer> {
    Optional<OfficeManagers> findByOfficeId(Integer officeId);
}