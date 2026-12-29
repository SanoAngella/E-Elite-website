package com.elitemedical.backend.service;

import com.elitemedical.backend.config.AdminLogin;
import com.elitemedical.backend.dto.ChangePasswordRequest;
import com.elitemedical.backend.dto.CreateAdminRequest;
import com.elitemedical.backend.repository.AdminUserRepository;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class AdminPolicyTest {
    @Test
    void productionCannotStartWithoutAuthenticatorKeys() {
        var env = new MockEnvironment();
        env.setActiveProfiles("prod");
        var users = mock(AdminUserRepository.class);
        assertThrows(IllegalStateException.class, () -> new AdminLogin(
                new AdminUserDetailsService(users), new BCryptPasswordEncoder(), users, env, ""));
    }

    @Test
    void bothFormsRequireLongPasswordsWithinBcryptByteLimit() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var create = new CreateAdminRequest();
            var change = new ChangePasswordRequest();
            create.setUsername("alice");
            change.setCurrentPassword("current");
            for (String password : new String[]{"x".repeat(15), "x".repeat(16), "é".repeat(36), "é".repeat(37)}) {
                create.setPassword(password);
                create.setConfirmPassword(password);
                change.setNewPassword(password);
                change.setConfirmPassword(password);
                boolean valid = password.length() == 16 || password.length() == 36;
                assertEquals(valid, validator.validate(create).isEmpty());
                assertEquals(valid, validator.validate(change).isEmpty());
            }
        }
    }
}
