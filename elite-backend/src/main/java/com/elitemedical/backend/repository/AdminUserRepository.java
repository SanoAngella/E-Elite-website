package com.elitemedical.backend.repository;

import com.elitemedical.backend.entity.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Data access for AdminUser. Looked up by username during login.
 */
public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByUsername(String username);

    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(value =
            "UPDATE admin_users SET last_totp_step = ?2 WHERE username = ?1 AND last_totp_step < ?2",
            nativeQuery = true)
    int consumeStep(String username, long step);
}
