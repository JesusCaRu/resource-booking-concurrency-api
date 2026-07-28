package com.booking.resourcebooking.reservation.service;

import com.booking.resourcebooking.exception.InvalidCancellationException;
import com.booking.resourcebooking.exception.InvalidReservationTimeException;
import com.booking.resourcebooking.reservation.domain.Reservation;
import com.booking.resourcebooking.user.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("ReservationValidator Business Rule Tests")
class ReservationValidatorTest {

    @Test
    @DisplayName("validateReservationTime should pass when start is future and end is after start")
    void validateReservationTime_should_succeed_when_validFutureDates() {
        LocalDateTime start = LocalDateTime.now().plusHours(2);
        LocalDateTime end = LocalDateTime.now().plusHours(4);

        assertDoesNotThrow(() -> ReservationValidator.validateReservationTime(start, end));
    }

    @Test
    @DisplayName("validateReservationTime should throw InvalidReservationTimeException when start is in the past")
    void validateReservationTime_should_throwException_when_startIsInPast() {
        LocalDateTime start = LocalDateTime.now().minusHours(1);
        LocalDateTime end = LocalDateTime.now().plusHours(1);

        assertThrows(InvalidReservationTimeException.class,
                () -> ReservationValidator.validateReservationTime(start, end));
    }

    @Test
    @DisplayName("validateReservationTime should throw InvalidReservationTimeException when end is before start")
    void validateReservationTime_should_throwException_when_endIsBeforeStart() {
        LocalDateTime start = LocalDateTime.now().plusHours(3);
        LocalDateTime end = LocalDateTime.now().plusHours(2);

        assertThrows(InvalidReservationTimeException.class,
                () -> ReservationValidator.validateReservationTime(start, end));
    }

    @ParameterizedTest
    @CsvSource({
            "3, true",   // 3 hours ahead -> eligible
            "5, true",   // 5 hours ahead -> eligible
            "1, false",  // 1 hour ahead -> ineligible (< 2h)
            "0, false"   // 0 hours ahead -> ineligible (< 2h)
    })
    @DisplayName("validateCancellationEligibility should enforce 2-hour minimum notice policy")
    void validateCancellationEligibility_should_enforcePolicy(int hoursAhead, boolean expectedValid) {
        Reservation reservation = new Reservation();
        reservation.setStartTime(LocalDateTime.now().plusHours(hoursAhead));

        if (expectedValid) {
            assertDoesNotThrow(() -> ReservationValidator.validateCancellationEligibility(reservation));
        } else {
            assertThrows(InvalidCancellationException.class,
                    () -> ReservationValidator.validateCancellationEligibility(reservation));
        }
    }
}
