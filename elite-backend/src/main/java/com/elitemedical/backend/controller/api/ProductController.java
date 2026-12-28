package com.elitemedical.backend.controller.api;

import com.elitemedical.backend.dto.ProductResponse;
import com.elitemedical.backend.entity.Product;
import com.elitemedical.backend.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public, read-only JSON endpoints for browsing the product catalogue.
 * No authentication required - anyone can view products.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/products or GET /api/products?category=imaging-and-diagnostics (slug or id both work). */
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(required = false) String category) {
        List<ProductResponse> products = productService.findAll(category).stream()
                .map(ProductResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(products);
    }

    /** GET /api/products/{id} - 404 (via GlobalExceptionHandler) if it doesn't exist. */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        Product product = productService.findById(id);
        return ResponseEntity.ok(ProductResponse.fromEntity(product));
    }
}
