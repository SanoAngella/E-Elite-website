package com.elitemedical.backend.dto;

import com.elitemedical.backend.entity.QuoteRequest;
import com.elitemedical.backend.entity.QuoteStatus;

import java.time.LocalDateTime;

/**
 * Outgoing shape for a QuoteRequest, returned as confirmation after a
 * public submission (and reused by the admin inbox view model).
 */
public class QuoteRequestResponse {

    private Long id;
    private Long productId;
    private String productName;
    private Integer quantity;
    private String customerName;
    private String organizationName;
    private String email;
    private String phone;
    private String message;
    private QuoteStatus status;
    private LocalDateTime createdAt;

    public QuoteRequestResponse() {
    }

    public QuoteRequestResponse(Long id, Long productId, String productName, Integer quantity, String customerName,
                                 String organizationName, String email, String phone, String message,
                                 QuoteStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.customerName = customerName;
        this.organizationName = organizationName;
        this.email = email;
        this.phone = phone;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static QuoteRequestResponse fromEntity(QuoteRequest quoteRequest) {
        return new QuoteRequestResponse(
                quoteRequest.getId(),
                quoteRequest.getProduct() != null ? quoteRequest.getProduct().getId() : null,
                quoteRequest.getProduct() != null ? quoteRequest.getProduct().getName() : null,
                quoteRequest.getQuantity(),
                quoteRequest.getCustomerName(),
                quoteRequest.getOrganizationName(),
                quoteRequest.getEmail(),
                quoteRequest.getPhone(),
                quoteRequest.getMessage(),
                quoteRequest.getStatus(),
                quoteRequest.getCreatedAt());
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getMessage() {
        return message;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
