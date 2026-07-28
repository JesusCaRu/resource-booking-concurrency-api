package com.booking.resourcebooking.reservation.service;

import com.booking.resourcebooking.exception.InvalidCancellationException;
import com.booking.resourcebooking.exception.InvalidReservationTimeException;
import com.booking.resourcebooking.reservation.domain.Reservation;

import java.time.LocalDateTime;

/**
 * Decoupled component dedicated exclusively to validating reservation business rules (SOLID Single Responsibility Principle).
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
public class ReservationValidator {

    private static final int CANCELLATION_MIN_HOURS_AHEAD = 2;

    /**
     * Validates reservation start and end time constraints.
     *
     * @param startTime reservation start time
     * @param endTime   reservation end time
     */
    public static void validateReservationTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new InvalidReservationTimeException("Start time and end time cannot be null");
        }

        if (!endTime.isAfter(startTime)) {
            throw new InvalidReservationTimeException("Reservation end time must be strictly after start time");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new InvalidReservationTimeException("Reservation cannot be placed in the past");
        }
    }

    /**
     * Validates cancellation eligibility policy: minimum 2 hours advance notice required.
     *
     * @param reservation reservation entity to cancel
     */
    public static void validateCancellationEligibility(Reservation reservation) {
        LocalDateTime minAllowedCancellationTime = reservation.getStartTime().minusHours(CANCELLATION_MIN_HOURS_AHEAD);
        if (LocalDateTime.now().isAfter(minAllowedCancellationTime)) {
            throw new InvalidCancellationException(
                    String.format("Cancellation policy violated: Reservations cannot be cancelled less than %d hours before start time.",
                            CANCELLATION_MIN_HOURS_AHEAD)
            );
        }
    }
}
