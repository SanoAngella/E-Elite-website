package com.elitemedical.backend.controller.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the admin panel's create flows end-to-end, including a real
 * multipart image upload, to prove the whole chain (form -> CSRF check ->
 * controller -> StorageService -> DB) works together, not just each piece
 * in isolation.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AdminPanelIntegrationTest {

    @Autowired
    private com.elitemedical.backend.repository.ProductRepository products;

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void useATempUploadDirectory(DynamicPropertyRegistry registry) {
        try {
            String location = Files.createTempDirectory("elite test uploads").toString();
            registry.add("elitemedical.storage.location", () -> location);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void creatingACategoryThenAProductWithAnUploadedImageSucceeds() throws Exception {
        mockMvc.perform(post("/admin/categories")
                        .with(csrf())
                        .param("name", "Test Category")
                        .param("slug", "test-category")
                        .param("description", "temporary, created by a test"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "/admin/categories"));

        var original = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(1200, 900, java.awt.image.BufferedImage.TYPE_INT_RGB), "jpg", original);
        MockMultipartFile image = new MockMultipartFile(
                "imageFile", "photo.jpg", "image/jpeg", original.toByteArray());

        mockMvc.perform(multipart("/admin/products")
                        .file(image)
                        .param("name", "Test Product")
                        .param("priceRwf", "10000").param("stock", "7")
                        .param("categoryId", "1")
                        .param("availability", "IN_STOCK")
                        .param("description", "temporary, created by a test")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "/admin/products"));

        var photo = products.findAll().stream().filter(p -> p.getName().equals("Test Product")).findFirst().orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(10000L, photo.getPriceRwf());
        org.junit.jupiter.api.Assertions.assertEquals(7, photo.getStock());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(photo.getImageUrl()))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().bytes(original.toByteArray()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidPhotoIsRejected() throws Exception {
        mockMvc.perform(multipart("/admin/products")
                        .file(new MockMultipartFile("imageFile", "photo.jpg", "image/jpeg", "invalid".getBytes()))
                        .param("name","Bad photo").param("categoryId","1").param("availability","IN_STOCK")
                        .with(csrf()))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash().attributeExists("errorMessage"));
    }

    @Test
    void categoryFormRejectsRequestsWithoutACsrfToken() throws Exception {
        mockMvc.perform(post("/admin/categories")
                        .param("name", "Should Be Rejected")
                        .param("slug", "should-be-rejected"))
                .andExpect(status().isForbidden());
    }
}
