package com.elitemedical.backend.service;

import com.elitemedical.backend.dto.QuoteRequestDto;
import com.elitemedical.backend.entity.Product;
import com.elitemedical.backend.entity.QuoteRequest;
import com.elitemedical.backend.entity.QuoteStatus;
import com.elitemedical.backend.exception.ResourceNotFoundException;
import com.elitemedical.backend.repository.QuoteRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for QuoteRequest: turns a public submission into a saved
 * record, links it to a Product when one was specified, and triggers the
 * staff notification email. Also backs the admin inbox view.
 */
@Service
public class QuoteRequestService {

    private final QuoteRequestRepository quoteRequestRepository;
    private final ProductService productService;
    private final EmailService emailService;

    public QuoteRequestService(QuoteRequestRepository quoteRequestRepository,
                                ProductService productService,
                                EmailService emailService) {
        this.quoteRequestRepository = quoteRequestRepository;
        this.productService = productService;
        this.emailService = emailService;
    }

    @Transactional
    public QuoteRequest submit(QuoteRequestDto dto) {
        QuoteRequest quoteRequest = new QuoteRequest();

        if (dto.getProductId() != null) {
            Product product = productService.findById(dto.getProductId());
            quoteRequest.setProduct(product);
        }

        quoteRequest.setQuantity(dto.getQuantity());
        quoteRequest.setCustomerName(dto.getCustomerName());
        quoteRequest.setOrganizationName(dto.getOrganizationName());
        quoteRequest.setEmail(dto.getEmail());
        quoteRequest.setPhone(dto.getPhone());
        quoteRequest.setMessage(dto.getMessage());
        quoteRequest.setStatus(QuoteStatus.NEW);

        QuoteRequest saved = quoteRequestRepository.save(quoteRequest);
        emailService.sendQuoteRequestNotification(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<QuoteRequest> findAll() {
        return quoteRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public QuoteRequest findById(Long id) {
        return quoteRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quote request not found with id " + id));
    }

    @Transactional
    public QuoteRequest updateStatus(Long id, QuoteStatus status) {
        QuoteRequest quoteRequest = findById(id);
        quoteRequest.setStatus(status);
        return quoteRequestRepository.save(quoteRequest);
    }
}
