package com.booking.resourcebooking.event;

/**
 * Interface defining notification publishing operations (Dependency Inversion Principle).
 */
public interface NotificationPublisher {

    /**
     * Publishes a reservation confirmed event asynchronously.
     *
     * @param event reservation confirmed event payload
     */
    void sendReservationConfirmation(ReservationConfirmedEvent event);
}
