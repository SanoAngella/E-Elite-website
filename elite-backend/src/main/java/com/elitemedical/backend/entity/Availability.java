package com.elitemedical.backend.entity;

/**
 * How readily a Product can be supplied.
 * IN_STOCK        - held in Elite Medical's own inventory in Kigali.
 * ORDER_ON_REQUEST - sourced from a supplier once a quote is accepted.
 */
public enum Availability {
    IN_STOCK,
    ORDER_ON_REQUEST
}
