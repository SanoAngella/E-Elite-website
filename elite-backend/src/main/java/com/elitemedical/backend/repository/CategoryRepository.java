package com.elitemedical.backend.repository;

import com.elitemedical.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data access for Category. Spring Data JPA generates the implementation
 * at runtime (findAll, findById, save, delete, ...) - no SQL to write by hand.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
