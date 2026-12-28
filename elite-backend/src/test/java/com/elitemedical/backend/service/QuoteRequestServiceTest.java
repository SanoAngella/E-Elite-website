package com.elitemedical.backend.service;

import com.elitemedical.backend.dto.QuoteRequestDto;
import com.elitemedical.backend.entity.Product;
import com.elitemedical.backend.entity.QuoteRequest;
import com.elitemedical.backend.repository.QuoteRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for QuoteRequestService - checks that submitting a quote
 * request links the product (or leaves it null for a general inquiry) and
 * always triggers the notification email.
 */
@ExtendWith(MockitoExtension.class)
class QuoteRequestServiceTest {

    @Mock
    private QuoteRequestRepository quoteRequestRepository;

    @Mock
    private ProductService productService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private QuoteRequestService quoteRequestService;

    @Test
    void submitWithProductIdLinksTheProduct() {
        Product product = new Product();
        when(productService.findById(5L)).thenReturn(product);
        when(quoteRequestRepository.save(any(QuoteRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QuoteRequestDto dto = validDto();
        dto.setProductId(5L);

        QuoteRequest saved = quoteRequestService.submit(dto);

        assertThat(saved.getProduct()).isEqualTo(product);
        verify(emailService).sendQuoteRequestNotification(saved);
    }

    @Test
    void submitWithoutProductIdIsAGeneralInquiry() {
        when(quoteRequestRepository.save(any(QuoteRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QuoteRequest saved = quoteRequestService.submit(validDto());

        assertThat(saved.getProduct()).isNull();
        verify(productService, never()).findById(any());
        verify(emailService).sendQuoteRequestNotification(saved);
    }

    private QuoteRequestDto validDto() {
        QuoteRequestDto dto = new QuoteRequestDto();
        dto.setQuantity(2);
        dto.setCustomerName("Jean Mugisha");
        dto.setEmail("jean@example.com");
        dto.setPhone("+250788123456");
        dto.setMessage("Please send a quote.");
        return dto;
    }
}
