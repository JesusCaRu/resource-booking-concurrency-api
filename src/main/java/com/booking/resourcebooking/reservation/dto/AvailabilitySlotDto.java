package com.booking.resourcebooking.reservation.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing an occupied or booked slot interval for a resource.
 */
public class AvailabilitySlotDto {

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public AvailabilitySlotDto() {
    }

    public AvailabilitySlotDto(LocalDateTime startTime, LocalDateTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
