package com.elitemedical.backend.filter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies QuoteRequestRateLimitFilter actually blocks a caller once they
 * exceed the configured limit. Overrides the limit to 2/hour (instead of
 * the production default of 5) via its own property set, so this test
 * gets its own isolated Spring context and doesn't share hit-counts with
 * the other test classes hitting POST /api/quote-requests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "elitemedical.rate-limit.quote-requests.max-requests=2")
class QuoteRequestRateLimitFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void blocksRequestsAfterTheConfiguredLimit() throws Exception {
        String body = """
                {
                  "quantity": 1,
                  "customerName": "Rate Limit Test",
                  "email": "ratelimit@example.com",
                  "phone": "0788000000",
                  "message": "test"
                }
                """;

        // First two requests are within the limit (2/hour configured above).
        mockMvc.perform(post("/api/quote-requests").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/quote-requests").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        // Third request from the same (test client) address is over the limit.
        mockMvc.perform(post("/api/quote-requests").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.status").value(429));
    }
}
