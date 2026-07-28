package com.booking.resourcebooking.exception;

/**
 * Thrown when a reservation cancellation violates policy rules (e.g. less than 2 hours notice).
 */
public class InvalidCancellationException extends RuntimeException {

    public InvalidCancellationException(String message) {
        super(message);
    }
}
