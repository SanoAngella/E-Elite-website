package com.elitemedical.backend.service;

import com.elitemedical.backend.entity.QuoteRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends the internal notification email that lets Elite Medical staff know
 * a new quote request has come in. Production SMTP credentials come from environment variables.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Value("${elitemedical.mail.enabled:false}")
    private boolean enabled;

    @Value("${spring.mail.username}")
    private String sender;

    private final JavaMailSender mailSender;
    private final String notificationRecipient;

    public EmailService(JavaMailSender mailSender,
                         @Value("${elitemedical.notification-email}") String notificationRecipient) {
        this.mailSender = mailSender;
        this.notificationRecipient = notificationRecipient;
    }

    /**
     * Emails a summary of a new quote request to the internal sales inbox.
     * Failures are logged, not thrown - a broken SMTP config must never
     * stop a customer's quote request from being saved.
     */
    public void sendQuoteRequestNotification(QuoteRequest quoteRequest) {
        if (!enabled) return;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(sender);
            message.setTo(notificationRecipient);
            message.setSubject("New quote request #" + quoteRequest.getId());
            message.setText(buildBody(quoteRequest));
            mailSender.send(message);
        } catch (MailException ex) {
            log.warn("Could not send quote request notification email for quote request id {}: {}",
                    quoteRequest.getId(), ex.getMessage());
        }
    }

    private String buildBody(QuoteRequest quoteRequest) {
        String productLine = quoteRequest.getProduct() != null
                ? quoteRequest.getProduct().getName()
                : "General inquiry (no specific product selected)";

        return """
                A new quote request has been submitted on the Elite Medical website.

                Product: %s
                Quantity: %s

                Customer: %s
                Organization: %s
                Email: %s
                Phone: %s

                Message:
                %s
                """.formatted(
                productLine,
                quoteRequest.getQuantity(),
                quoteRequest.getCustomerName(),
                quoteRequest.getOrganizationName() != null ? quoteRequest.getOrganizationName() : "-",
                quoteRequest.getEmail(),
                quoteRequest.getPhone(),
                quoteRequest.getMessage() != null ? quoteRequest.getMessage() : "-");
    }
}
