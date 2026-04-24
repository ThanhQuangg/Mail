package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findByUsername(String username);
    Optional<Users> findByEmail(String email);
    Optional<Users> findByRefId(String refId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}