package com.elitemedical.backend.dto;

import com.elitemedical.backend.entity.Category;
import jakarta.validation.constraints.NotBlank;

/**
 * Incoming payload for creating/updating a Category (used by admin forms).
 */
public class CategoryRequest {

    /** Pre-fills the admin edit form with an existing category's values. */
    public static CategoryRequest fromEntity(Category category) {
        CategoryRequest request = new CategoryRequest();
        request.setName(category.getName());
        request.setDescription(category.getDescription());
        request.setSlug(category.getSlug());
        return request;
    }

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Slug is required")
    private String slug;

    public CategoryRequest() {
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

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }
}
