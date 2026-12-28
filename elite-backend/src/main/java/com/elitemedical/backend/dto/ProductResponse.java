package com.elitemedical.backend.dto;

import com.elitemedical.backend.entity.Availability;
import com.elitemedical.backend.entity.Product;

/**
 * Outgoing shape for a Product returned by the public JSON API.
 * Flattens the category down to id + name so clients don't need a
 * second request just to show the category label.
 */
public class ProductResponse {

    private Long priceRwf;
    private Integer stock;
    public Long getPriceRwf() { return priceRwf; }
    public Integer getStock() { return stock; }
    private Long id;
    private String name;
    private String description;
    private Long categoryId;
    private String categoryName;
    private String imageUrl;
    private String certification;
    private Availability availability;
    private String specSheetUrl;

    public ProductResponse() {
    }

    public ProductResponse(Long id, String name, String description, Long categoryId, String categoryName,
                            String imageUrl, String certification, Availability availability, String specSheetUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.imageUrl = imageUrl;
        this.certification = certification;
        this.availability = availability;
        this.specSheetUrl = specSheetUrl;
    }

    public static ProductResponse fromEntity(Product product) {
        ProductResponse result = new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getImageUrl(),
                product.getCertification(),
                product.getAvailability(),
                product.getSpecSheetUrl());
        result.priceRwf = product.getPriceRwf();
        result.stock = product.getStock();
        return result;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCertification() {
        return certification;
    }

    public Availability getAvailability() {
        return availability;
    }

    public String getSpecSheetUrl() {
        return specSheetUrl;
    }
}
