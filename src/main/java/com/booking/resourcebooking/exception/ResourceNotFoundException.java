package com.booking.resourcebooking.exception;

/**
 * Thrown when a requested resource or entity cannot be found by its identifier.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
