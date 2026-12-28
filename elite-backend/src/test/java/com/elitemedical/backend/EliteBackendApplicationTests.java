package com.elitemedical.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: verifies the full application context (all controllers,
 * services, repositories, security config) wires up without errors,
 * using the local (H2) profile.
 */
@SpringBootTest
class EliteBackendApplicationTests {

    @Test
    void contextLoads() {
    }
}
