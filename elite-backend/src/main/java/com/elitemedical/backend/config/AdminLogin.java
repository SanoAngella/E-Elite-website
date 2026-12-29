package com.elitemedical.backend.config;

import com.elitemedical.backend.repository.AdminUserRepository;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminLogin implements AuthenticationManager {
    private static final Logger audit = LoggerFactory.getLogger("admin.audit");
    private final DaoAuthenticationProvider passwords;
    private final AdminUserRepository users;
    private final Properties secrets = new Properties();
    private final Cache<String, AtomicInteger> attempts = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(15)).maximumSize(20000).build();

    public AdminLogin(UserDetailsService details, PasswordEncoder encoder, AdminUserRepository users,
                      Environment env, @Value("${ADMIN_TOTP_FILE:}") String file) throws IOException {
        this.users = users;
        passwords = new DaoAuthenticationProvider(details);
        passwords.setPasswordEncoder(encoder);
        if (!file.isBlank()) {
            try (var stream = Files.newInputStream(Path.of(file))) {
                secrets.load(stream);
            }
        }
        if (!file.isBlank() || env.acceptsProfiles(Profiles.of("prod"))) {
            if (secrets.isEmpty() || secrets.stringPropertyNames().stream()
                    .anyMatch(key -> !secrets.getProperty(key).matches("[A-Z2-7]{32}"))
                    || secrets.values().stream().distinct().count() != secrets.size()) {
                throw new IllegalStateException("Configure ADMIN_TOTP_FILE with distinct 32-character Base32 keys.");
            }
        }
    }

    public boolean isMfaRequired() {
        return !secrets.isEmpty();
    }

    // Only the form filter supplies these details. Never persist the code in the session.
    static final class LoginDetails {
        final String ip;
        final transient String code;
        LoginDetails(String ip, String code) {
            this.ip = ip;
            this.code = code;
        }
    }

    @Override
    public Authentication authenticate(Authentication request) {
        LoginDetails details = (LoginDetails) request.getDetails();
        ((AbstractAuthenticationToken) request).setDetails(null);
        String name = request.getName();
        if (name.length() > 255 || request.getCredentials().toString()
                .getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) throw denied();
        String account = "account:" + name;
        if (increment("ip:" + details.ip) > 30 || increment(account) > 5) {
            audit.warn("event=login outcome=throttled");
            throw denied();
        }
        try {
            Authentication verified = passwords.authenticate(request);
            if (isMfaRequired() && !consumeCode(verified.getName(), details.code)) throw denied();
            attempts.invalidate(account);
            ((AbstractAuthenticationToken) verified).eraseCredentials();
            audit.info("event=login outcome=accepted actor={}", actor(verified.getName()));
            return verified;
        } catch (org.springframework.security.core.AuthenticationException ex) {
            audit.warn("event=login outcome=rejected");
            throw denied();
        }
    }

    static String actor(String name) {
        return name.replaceAll("[^A-Za-z0-9._@-]", "_");
    }

    private int increment(String key) {
        return attempts.get(key, ignored -> new AtomicInteger()).incrementAndGet();
    }

    private BadCredentialsException denied() {
        return new BadCredentialsException("Login failed");
    }

    private boolean consumeCode(String username, String code) {
        String secret = secrets.getProperty(username);
        if (secret == null || code == null || !code.matches("[0-9]{6}")) return false;
        long now = Instant.now().getEpochSecond() / 30;
        var generator = new DefaultCodeGenerator();
        try {
            for (long step = now - 1; step <= now + 1; step++) {
                if (generator.generate(secret, step).equals(code)) {
                    return users.consumeStep(username, step) == 1;
                }
            }
        } catch (dev.samstevens.totp.exceptions.CodeGenerationException ex) {
            audit.error("event=totp outcome=unavailable");
        }
        return false;
    }
}
