package com.booking.resourcebooking.exception;

/**
 * Thrown when reservation dates are invalid (e.g. past dates or start time after end time).
 */
public class InvalidReservationTimeException extends RuntimeException {

    public InvalidReservationTimeException(String message) {
        super(message);
    }
}
