package com.elitemedical.backend.repository;

import com.elitemedical.backend.entity.QuoteRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Data access for QuoteRequest, used by the admin inbox view.
 */
public interface QuoteRequestRepository extends JpaRepository<QuoteRequest, Long> {

    /**
     * "left join fetch" (not an inner join) because product is nullable -
     * a general inquiry has no linked product, and an inner join would
     * silently drop those rows. Needed because the admin inbox template
     * reads quoteRequest.product.name after the transaction has closed
     * (spring.jpa.open-in-view=false).
     */
    @Query("select qr from QuoteRequest qr left join fetch qr.product order by qr.createdAt desc")
    List<QuoteRequest> findAllByOrderByCreatedAtDesc();
}
