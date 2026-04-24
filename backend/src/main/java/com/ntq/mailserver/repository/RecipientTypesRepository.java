package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.RecipientTypes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecipientTypesRepository extends JpaRepository<RecipientTypes, Integer> {
    Optional<RecipientTypes> findByTypeName(String typeName);
    boolean existsByTypeName(String typeName);
}