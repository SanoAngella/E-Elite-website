package com.elitemedical.backend.repository;

import com.elitemedical.backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Data access for Product, including lookups scoped to a single category.
 *
 * Category is @ManyToOne(LAZY) on Product, and the app runs with
 * spring.jpa.open-in-view=false, so the Hibernate session is closed as
 * soon as a service method returns. Every query here uses "join fetch" to
 * load the category in the same query - otherwise controllers/templates
 * that read product.getCategory() after the transaction ends would hit a
 * LazyInitializationException.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("select p from Product p join fetch p.category")
    List<Product> findAll();

    @Query("select p from Product p join fetch p.category where p.id = :id")
    Optional<Product> findById(@Param("id") Long id);

    @Query("select p from Product p join fetch p.category where p.category.id = :categoryId")
    List<Product> findByCategoryId(@Param("categoryId") Long categoryId);

    @Query("select p from Product p join fetch p.category where p.category.slug = :slug")
    List<Product> findByCategorySlug(@Param("slug") String slug);
}
