package com.elitemedical.backend.dto;

import com.elitemedical.backend.entity.Availability;
import com.elitemedical.backend.entity.Product;
import jakarta.validation.constraints.*;

/**
 * Incoming payload for creating/updating a Product (used by admin forms).
 */
public class ProductRequest {

    /** Pre-fills the admin edit form with an existing product's values. */
    public static ProductRequest fromEntity(Product product) {
        ProductRequest request = new ProductRequest();
        request.setName(product.getName());
        request.setDescription(product.getDescription());
        request.setCategoryId(product.getCategory() != null ? product.getCategory().getId() : null);
        request.setImageUrl(product.getImageUrl());
        request.setCertification(product.getCertification());
        request.setAvailability(product.getAvailability());
        request.setSpecSheetUrl(product.getSpecSheetUrl());
        request.setPriceRwf(product.getPriceRwf());
        request.setStock(product.getStock());
        request.setVersion(product.getVersion());
        return request;
    }

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 2000)
    private String description;

    @NotNull(message = "Category is required")
    private Long categoryId;

    @Size(max = 255)
    @Pattern(regexp = "^(?:https?://[^\\s]+|/uploads/products/[a-z-]+/[A-Za-z0-9.-]+)?$", message = "Use an HTTP(S) URL or an uploaded file")
    private String imageUrl;

    @Size(max = 255)
    private String certification;

    @NotNull(message = "Availability is required")
    private Availability availability;

    @Size(max = 255)
    @Pattern(regexp = "^(?:https?://[^\\s]+|/uploads/products/[a-z-]+/[A-Za-z0-9.-]+)?$", message = "Use an HTTP(S) URL or an uploaded file")
    private String specSheetUrl;

    @Positive @Max(10000000000L)
    private Long priceRwf;
    @PositiveOrZero
    private Integer stock;
    public Long getPriceRwf() { return priceRwf; }
    public Integer getStock() { return stock; }
    public void setPriceRwf(Long priceRwf) { this.priceRwf = priceRwf; }
    public void setStock(Integer stock) { this.stock = stock; }
    public long getVersion() { return version; }
    private long version;
    public void setVersion(long version) { this.version = version; }

    public ProductRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCertification() {
        return certification;
    }

    public void setCertification(String certification) {
        this.certification = certification;
    }

    public Availability getAvailability() {
        return availability;
    }

    public void setAvailability(Availability availability) {
        this.availability = availability;
    }

    public String getSpecSheetUrl() {
        return specSheetUrl;
    }

    public void setSpecSheetUrl(String specSheetUrl) {
        this.specSheetUrl = specSheetUrl;
    }
}
