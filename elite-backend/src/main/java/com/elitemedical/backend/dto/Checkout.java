package com.elitemedical.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;

public record Checkout(
        @NotNull UUID requestKey,
        @NotBlank @Size(max=150) String customerName,
        @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(max=40) String phone,
        @NotBlank @Size(max=500) String deliveryAddress,
        @NotEmpty @Size(max=50) List<@NotNull @Valid Item> items) {

    public record Item(@NotNull @Positive Long productId,
                       @Min(1) @Max(999) int quantity,
                       @Positive @Max(10000000000L) long expectedPriceRwf) {}
}
