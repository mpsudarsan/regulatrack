package com.regulatrack.exception;

/**
 * Exception thrown when a requested resource (User, Customer, Alert, Report) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
