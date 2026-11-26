package com.regulatrack.exception;

/**
 * Exception thrown when business validation fails or invalid state transitions are requested.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
