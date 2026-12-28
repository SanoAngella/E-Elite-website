package com.elitemedical.backend.entity;

/**
 * Workflow state of a QuoteRequest as staff work through it.
 * NEW       - just submitted by a customer, nobody has actioned it yet.
 * CONTACTED - a staff member has reached out to the customer.
 * CLOSED    - the request has been resolved (quote sent, order placed, or declined).
 */
public enum QuoteStatus {
    NEW,
    CONTACTED,
    CLOSED
}
