package com.elitemedical.backend.service;

import com.elitemedical.backend.entity.AdminUser;
import com.elitemedical.backend.repository.AdminUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Bridges our AdminUser entity to Spring Security. When someone submits
 * the admin login form, Spring Security calls loadUserByUsername() here
 * and then compares the submitted password against the BCrypt hash.
 */
@Service
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;

    public AdminUserDetailsService(AdminUserRepository adminUserRepository) {
        this.adminUserRepository = adminUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AdminUser adminUser = adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No admin user found with username " + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(adminUser.getUsername())
                .password(adminUser.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + adminUser.getRole())))
                .build();
    }
}
