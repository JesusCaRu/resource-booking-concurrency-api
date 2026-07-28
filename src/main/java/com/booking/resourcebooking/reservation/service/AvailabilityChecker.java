package com.booking.resourcebooking.reservation.service;

import com.booking.resourcebooking.reservation.domain.Reservation;
import com.booking.resourcebooking.reservation.domain.ReservationRepository;
import com.booking.resourcebooking.reservation.domain.ReservationStatus;
import com.booking.resourcebooking.reservation.dto.AvailabilitySlotDto;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Decoupled component dedicated to checking time slot availability and overlaps (SOLID Single Responsibility Principle).
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@Component
public class AvailabilityChecker {

    private final ReservationRepository reservationRepository;

    public AvailabilityChecker(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    /**
     * Checks if an overlapping confirmed reservation exists for a resource and time range.
     *
     * @param resourceId target resource ID
     * @param startTime  requested start time
     * @param endTime    requested end time
     * @return true if an overlap exists, false if available
     */
    public boolean hasOverlap(Long resourceId, LocalDateTime startTime, LocalDateTime endTime) {
        return reservationRepository.existsOverlappingReservation(
                resourceId, startTime, endTime, ReservationStatus.CONFIRMED
        );
    }

    /**
     * Fetches all occupied slot intervals for a resource between start and end date/time.
     *
     * @param resourceId target resource ID
     * @param start      range start
     * @param end        range end
     * @return list of occupied availability slot DTOs
     */
    public List<AvailabilitySlotDto> getOccupiedSlots(Long resourceId, LocalDateTime start, LocalDateTime end) {
        List<Reservation> reservations = reservationRepository.findOverlappingReservations(
                resourceId, start, end, ReservationStatus.CONFIRMED
        );
        return reservations.stream()
                .map(r -> new AvailabilitySlotDto(r.getStartTime(), r.getEndTime()))
                .collect(Collectors.toList());
    }
}
