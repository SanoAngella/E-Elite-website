package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.entity.AdminUser;
import com.elitemedical.backend.repository.AdminUserRepository;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import java.nio.file.Files;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminLoginTest {
    private static final String KEY = new DefaultSecretGenerator().generate();
    private static final String BOB = new DefaultSecretGenerator().generate();
    private final String password = UUID.randomUUID().toString();
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;
    @Autowired AdminUserRepository users;

    @DynamicPropertySource
    static void keys(DynamicPropertyRegistry registry) throws Exception {
        var file = Files.createTempFile("test-admin-", ".properties");
        file.toFile().deleteOnExit();
        Files.writeString(file, "alice=" + KEY + "\nbob=" + BOB);
        registry.add("ADMIN_TOTP_FILE", file::toString);
    }

    private String code() throws Exception {
        return new DefaultCodeGenerator().generate(KEY, Instant.now().getEpochSecond() / 30);
    }

    @Test
    void requiresBothFactorsAndRejectsReplay() throws Exception {
        users.saveAndFlush(new AdminUser("alice", encoder.encode(password), "ADMIN"));
        mvc.perform(get("/admin/login")).andExpect(content().string(org.hamcrest.Matchers.containsString("Authenticator code")))
                .andExpect(header().exists("Content-Security-Policy"));
        mvc.perform(post("/admin/login").param("username", "alice").param("password", password))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/login").with(csrf()).param("username", "alice").param("password", password))
                .andExpect(unauthenticated());
        String code = code();
        var result = mvc.perform(post("/admin/login").with(csrf()).param("username", "alice").param("password", password)
                .param("code", code)).andExpect(authenticated().withUsername("alice")).andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) result.getRequest().getSession(false);
        mvc.perform(get("/admin/dashboard").session(session)).andExpect(status().isOk());
        mvc.perform(post("/admin/logout").session(session).with(csrf())).andExpect(unauthenticated());
        mvc.perform(post("/admin/login").with(csrf()).param("username", "alice").param("password", password)
                .param("code", code)).andExpect(unauthenticated());
    }

    @Test
    void throttlesAfterFiveFailures() throws Exception {
        users.saveAndFlush(new AdminUser("bob", encoder.encode(password), "ADMIN"));
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/admin/login").with(csrf()).param("username", "bob").param("password", "incorrect"))
                    .andExpect(unauthenticated());
        }
        mvc.perform(post("/admin/login").with(csrf()).param("username", "bob").param("password", password)
                .param("code", new DefaultCodeGenerator().generate(BOB, Instant.now().getEpochSecond() / 30))).andExpect(unauthenticated());
    }
}
