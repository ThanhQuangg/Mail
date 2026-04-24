package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.Positions;
import com.ntq.mailserver.enums.RecipientTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PositionRepository extends JpaRepository<Positions, Integer> {
//    Optional<RecipientTypes> findByTypeName(String typeName);
}