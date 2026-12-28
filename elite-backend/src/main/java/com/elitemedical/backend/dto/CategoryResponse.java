package com.elitemedical.backend.dto;

import com.elitemedical.backend.entity.Category;

/**
 * Outgoing shape for a Category returned by the public JSON API.
 * Kept separate from the entity so the API contract doesn't change
 * every time the entity's internals change.
 */
public class CategoryResponse {

    private Long id;
    private String name;
    private String description;
    private String slug;

    public CategoryResponse() {
    }

    public CategoryResponse(Long id, String name, String description, String slug) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.slug = slug;
    }

    public static CategoryResponse fromEntity(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getSlug());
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

    public String getSlug() {
        return slug;
    }
}
