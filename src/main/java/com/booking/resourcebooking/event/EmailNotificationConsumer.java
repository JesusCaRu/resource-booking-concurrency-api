package com.booking.resourcebooking.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Consumer listening to the reservation confirmation RabbitMQ queue.
 * Implements idempotency control to prevent sending duplicate emails.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@Component
public class EmailNotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationConsumer.class);

    // In-memory set tracking processed reservation IDs for idempotency
    private final Set<Long> processedReservationIds = ConcurrentHashMap.newKeySet();

    @RabbitListener(queues = "${messaging.rabbitmq.queue}")
    public void processReservationConfirmation(ReservationConfirmedEvent event) {
        if (event == null || event.getReservationId() == null) {
            log.warn("Received empty or invalid ReservationConfirmedEvent");
            return;
        }

        // Idempotency check
        if (processedReservationIds.contains(event.getReservationId())) {
            log.info("Idempotency guard: ReservationId {} has already been processed. Skipping email dispatch.",
                    event.getReservationId());
            return;
        }

        log.info("==========================================================================");
        log.info("SIMULATED EMAIL NOTIFICATION DISPATCHED");
        log.info("To: {}", event.getUserEmail());
        log.info("Subject: Confirmation for Reservation #{}", event.getReservationId());
        log.info("Resource: {}", event.getResourceName());
        log.info("Slot: {} to {}", event.getStartTime(), event.getEndTime());
        log.info("==========================================================================");

        // Mark reservation ID as processed
        processedReservationIds.add(event.getReservationId());
    }
}
