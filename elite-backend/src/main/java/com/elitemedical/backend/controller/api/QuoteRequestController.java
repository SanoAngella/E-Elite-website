package com.elitemedical.backend.controller.api;

import com.elitemedical.backend.dto.QuoteRequestDto;
import com.elitemedical.backend.dto.QuoteRequestResponse;
import com.elitemedical.backend.entity.QuoteRequest;
import com.elitemedical.backend.service.QuoteRequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public endpoint customers use to request a quote. No authentication
 * required.
 */
@RestController
@RequestMapping("/api/quote-requests")
public class QuoteRequestController {

    private final QuoteRequestService quoteRequestService;

    public QuoteRequestController(QuoteRequestService quoteRequestService) {
        this.quoteRequestService = quoteRequestService;
    }

    /** POST /api/quote-requests - @Valid triggers Bean Validation on QuoteRequestDto. */
    @PostMapping
    public ResponseEntity<QuoteRequestResponse> submitQuoteRequest(@Valid @RequestBody QuoteRequestDto dto) {
        QuoteRequest saved = quoteRequestService.submit(dto);
        return ResponseEntity.status(201).body(QuoteRequestResponse.fromEntity(saved));
    }
}
