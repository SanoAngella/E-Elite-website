package com.elitemedical.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Incoming payload for creating a new admin login (used by the admin panel).
 */
public class CreateAdminRequest {

    @NotBlank(message = "Username is required")
    @jakarta.validation.constraints.Pattern(regexp = "[A-Za-z0-9._-]{1,64}",
            message = "Use up to 64 letters, digits, periods, underscores or hyphens")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 16, max = 72, message = "Password must be 16 or more characters, up to 72 bytes")
    private String password;

    @NotBlank(message = "Please confirm the password")
    private String confirmPassword;

    public CreateAdminRequest() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    @jakarta.validation.constraints.AssertTrue(message = "Password exceeds 72 UTF-8 bytes")
    public boolean isPasswordSizeValid() {
        return password == null || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72;
    }
}
