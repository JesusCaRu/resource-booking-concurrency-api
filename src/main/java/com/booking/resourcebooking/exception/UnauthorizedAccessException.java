package com.booking.resourcebooking.exception;

/**
 * Thrown when a user attempts to modify or access a resource they do not own or have rights to.
 */
public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
