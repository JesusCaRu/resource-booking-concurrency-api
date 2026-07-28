package com.booking.resourcebooking.event;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Event payload emitted asynchronously upon successful reservation confirmation.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
public class ReservationConfirmedEvent implements Serializable {

    private Long reservationId;
    private Long userId;
    private String userEmail;
    private String resourceName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public ReservationConfirmedEvent() {
    }

    public ReservationConfirmedEvent(Long reservationId, Long userId, String userEmail, String resourceName, LocalDateTime startTime, LocalDateTime endTime) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.userEmail = userEmail;
        this.resourceName = resourceName;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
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
