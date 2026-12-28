package com.elitemedical.backend.service;

import com.elitemedical.backend.dto.ProductRequest;
import com.elitemedical.backend.entity.Availability;
import com.elitemedical.backend.entity.Category;
import com.elitemedical.backend.entity.Product;
import com.elitemedical.backend.exception.ResourceNotFoundException;
import com.elitemedical.backend.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ProductService - no Spring context, dependencies are
 * mocked, so these run in milliseconds.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryService categoryService;

    private ProductService productService;

    @Test
    void findAllWithoutCategoryReturnsEverything() {
        productService = new ProductService(productRepository, categoryService);
        when(productRepository.findAll()).thenReturn(List.of(new Product()));

        List<Product> result = productService.findAll(null);

        assertThat(result).hasSize(1);
        verify(productRepository, never()).findByCategoryId(any());
        verify(productRepository, never()).findByCategorySlug(any());
    }

    @Test
    void findAllWithNumericCategoryFiltersById() {
        productService = new ProductService(productRepository, categoryService);
        when(productRepository.findByCategoryId(3L)).thenReturn(List.of(new Product()));

        List<Product> result = productService.findAll("3");

        assertThat(result).hasSize(1);
        verify(productRepository).findByCategoryId(3L);
    }

    @Test
    void findAllWithNonNumericCategoryFiltersBySlug() {
        productService = new ProductService(productRepository, categoryService);
        when(productRepository.findByCategorySlug("imaging-and-diagnostics")).thenReturn(List.of(new Product()));

        List<Product> result = productService.findAll("imaging-and-diagnostics");

        assertThat(result).hasSize(1);
        verify(productRepository).findByCategorySlug("imaging-and-diagnostics");
    }

    @Test
    void findByIdThrowsWhenMissing() {
        productService = new ProductService(productRepository, categoryService);
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createLooksUpCategoryAndSaves() {
        productService = new ProductService(productRepository, categoryService);
        Category category = new Category("Imaging", "desc", "imaging");
        when(categoryService.findById(1L)).thenReturn(category);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductRequest request = new ProductRequest();
        request.setName("X-Ray Machine");
        request.setCategoryId(1L);
        request.setAvailability(Availability.IN_STOCK);

        Product saved = productService.create(request);

        assertThat(saved.getName()).isEqualTo("X-Ray Machine");
        assertThat(saved.getCategory()).isEqualTo(category);
    }
}
