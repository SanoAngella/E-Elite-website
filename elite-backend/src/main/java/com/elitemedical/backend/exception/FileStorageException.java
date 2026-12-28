package com.elitemedical.backend.exception;

/**
 * Thrown when an uploaded file is rejected (wrong type, too large, empty)
 * or can't be written to storage. Caught by AdminExceptionHandler and
 * turned into a friendly redirect instead of a stack trace.
 */
public class FileStorageException extends RuntimeException {

    public FileStorageException(String message) {
        super(message);
    }

    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
