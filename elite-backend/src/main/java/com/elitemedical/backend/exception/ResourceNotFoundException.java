package com.elitemedical.backend.exception;

/**
 * Thrown when a requested entity (Product, Category, ...) doesn't exist.
 * Caught by GlobalExceptionHandler and turned into a 404 JSON response.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
