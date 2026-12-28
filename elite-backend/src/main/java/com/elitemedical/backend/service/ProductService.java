package com.elitemedical.backend.service;

import com.elitemedical.backend.dto.ProductRequest;
import com.elitemedical.backend.entity.Category;
import com.elitemedical.backend.entity.Product;
import com.elitemedical.backend.exception.ResourceNotFoundException;
import com.elitemedical.backend.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for Product: looks up the Category for a given
 * ProductRequest and keeps the entity in sync with it.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    /**
     * Lists every product, optionally narrowed to one category.
     * Accepts either a numeric category id or a category slug, since the
     * public API takes both as a plain ?category= string.
     */
    @Transactional(readOnly = true)
    public List<Product> findAll(String category) {
        if (category == null || category.isBlank()) {
            return productRepository.findAll();
        }
        try {
            Long categoryId = Long.parseLong(category);
            return productRepository.findByCategoryId(categoryId);
        } catch (NumberFormatException notNumeric) {
            return productRepository.findByCategorySlug(category);
        }
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    @Transactional
    public Product create(ProductRequest request) {
        Category category = categoryService.findById(request.getCategoryId());
        Product product = new Product(
                request.getName(),
                request.getDescription(),
                category,
                request.getImageUrl(),
                request.getCertification(),
                request.getAvailability(),
                request.getSpecSheetUrl());
        product.setPriceRwf(request.getPriceRwf());
        product.setStock(request.getStock());
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, ProductRequest request) {
        Product product = findById(id);
        Category category = categoryService.findById(request.getCategoryId());
        if (product.getVersion() != request.getVersion()) {
            throw new org.springframework.dao.OptimisticLockingFailureException("Product changed");
        }
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        product.setImageUrl(request.getImageUrl());
        product.setCertification(request.getCertification());
        product.setAvailability(request.getAvailability());
        product.setSpecSheetUrl(request.getSpecSheetUrl());
        product.setPriceRwf(request.getPriceRwf());
        product.setStock(request.getStock());
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        productRepository.delete(product);
    }
}
