package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.Offices;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfficeRepository extends JpaRepository<Offices, Integer> {
}