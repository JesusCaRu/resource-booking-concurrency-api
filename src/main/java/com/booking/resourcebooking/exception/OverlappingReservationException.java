package com.booking.resourcebooking.exception;

/**
 * Thrown when a reservation request conflicts with an existing confirmed reservation slot.
 */
public class OverlappingReservationException extends RuntimeException {

    public OverlappingReservationException(String message) {
        super(message);
    }
}
