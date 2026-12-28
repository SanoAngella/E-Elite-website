package com.elitemedical.backend.service;

import com.elitemedical.backend.dto.ChangePasswordRequest;
import com.elitemedical.backend.dto.CreateAdminRequest;
import com.elitemedical.backend.entity.AdminUser;
import com.elitemedical.backend.exception.ResourceNotFoundException;
import com.elitemedical.backend.repository.AdminUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for managing admin panel logins: creating new ones,
 * deleting old ones, and letting an admin change their own password.
 * Separate from AdminUserDetailsService, which only reads AdminUser data
 * for Spring Security to authenticate against - this is the CRUD side.
 */
@Service
public class AdminAccountService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountService(AdminUserRepository adminUserRepository, PasswordEncoder passwordEncoder) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<AdminUser> findAll() {
        return adminUserRepository.findAll();
    }

    @Transactional
    public AdminUser create(CreateAdminRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        if (adminUserRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username \"" + request.getUsername() + "\" is already taken.");
        }
        AdminUser adminUser = new AdminUser(
                request.getUsername(), passwordEncoder.encode(request.getPassword()), "ADMIN");
        return adminUserRepository.save(adminUser);
    }

    /**
     * Deletes an admin account, guarding against the two ways an admin
     * could accidentally lock everyone (including themselves) out of the
     * panel: deleting their own currently-logged-in account, or deleting
     * the very last admin account left.
     */
    @Transactional
    public void delete(Long id, String currentUsername) {
        AdminUser adminUser = adminUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found with id " + id));

        if (adminUser.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("You cannot delete your own account while logged in.");
        }
        if (adminUserRepository.count() <= 1) {
            throw new IllegalArgumentException("Cannot delete the last remaining admin account.");
        }
        adminUserRepository.delete(adminUser);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New passwords do not match.");
        }
        AdminUser adminUser = adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found: " + username));
        if (!passwordEncoder.matches(request.getCurrentPassword(), adminUser.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        adminUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        adminUserRepository.save(adminUser);
    }
}
