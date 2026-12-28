package com.elitemedical.backend.controller.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests for the public JSON API, run against the real Spring
 * context (H2, real security config, real DataSeeder-seeded data) via
 * MockMvc - no mocks, so this exercises controller, service, repository
 * and GlobalExceptionHandler together.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PublicApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listCategoriesReturnsTheSeededCategories() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.slug == 'mis-solutions')]").exists());
    }

    @Test
    void getProductReturns404JsonForUnknownId() throws Exception {
        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/products/999999"));
    }

    @Test
    void submitQuoteRequestWithInvalidDataReturns400WithFieldErrors() throws Exception {
        String invalidBody = """
                {"quantity": -1, "email": "not-an-email"}
                """;

        mockMvc.perform(post("/api/quote-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.quantity").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.customerName").exists());
    }

    @Test
    void submitValidGeneralInquiryReturns201() throws Exception {
        String validBody = """
                {
                  "quantity": 1,
                  "customerName": "Alice Uwase",
                  "email": "alice@example.com",
                  "phone": "0788000000",
                  "message": "General inquiry about lab equipment"
                }
                """;

        mockMvc.perform(post("/api/quote-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.productId").doesNotExist());
    }
}
