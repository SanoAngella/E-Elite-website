package com.elitemedical.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * A piece of medical equipment offered by Elite Medical.
 * Products without a price or stock count remain available for enquiries.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    private String imageUrl;

    /** e.g. "FDA Approved", "CE Marked". */
    private String certification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Availability availability;

    /** Link to a downloadable spec sheet PDF; optional. */
    private String specSheetUrl;

    private Long priceRwf;
    private Integer stock;
    public Long getPriceRwf() { return priceRwf; }
    public Integer getStock() { return stock; }
    public void setPriceRwf(Long priceRwf) { this.priceRwf = priceRwf; }
    public void setStock(Integer stock) { this.stock = stock; }
    public long getVersion() { return version; }
    @jakarta.persistence.Version
    private long version;

    public Product() {
    }

    public Product(String name, String description, Category category, String imageUrl,
                    String certification, Availability availability, String specSheetUrl) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.imageUrl = imageUrl;
        this.certification = certification;
        this.availability = availability;
        this.specSheetUrl = specSheetUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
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
