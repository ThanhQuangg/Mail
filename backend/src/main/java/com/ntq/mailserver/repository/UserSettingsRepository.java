package com.ntq.mailserver.repository;

import com.ntq.mailserver.entity.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSettingsRepository extends JpaRepository<UserSettings, Integer> {
    @Query("SELECT us FROM UserSettings us WHERE us.user.userId = :userId")
    Optional<UserSettings> findByUserId(Integer userId);
}