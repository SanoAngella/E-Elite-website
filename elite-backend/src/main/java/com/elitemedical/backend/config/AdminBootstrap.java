package com.elitemedical.backend.config;

import com.elitemedical.backend.entity.AdminUser;
import com.elitemedical.backend.repository.AdminUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {
    private final AdminUserRepository users;
    private final PasswordEncoder encoder;
    private final String password;
    private final boolean production;

    public AdminBootstrap(AdminUserRepository users, PasswordEncoder encoder, Environment environment,
                           @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") String password) {
        this.production = environment.acceptsProfiles(Profiles.of("prod"));
        this.users = users;
        this.encoder = encoder;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (users.count() == 0) {
            if (!production && password.isBlank()) {
                org.slf4j.LoggerFactory.getLogger(AdminBootstrap.class).info(
                        "Set BOOTSTRAP_ADMIN_PASSWORD on startup to create the first local admin.");
                return;
            }
            if (password.isBlank() || password.length() < 16 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException("Set BOOTSTRAP_ADMIN_PASSWORD (16 characters minimum, 72 bytes maximum) for first startup.");
            }
            users.save(new AdminUser("admin", encoder.encode(password), "ADMIN"));
        }
    }
}
