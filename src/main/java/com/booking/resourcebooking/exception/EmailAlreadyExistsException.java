package com.booking.resourcebooking.exception;

/**
 * Thrown when trying to register a user with an already registered email address.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
