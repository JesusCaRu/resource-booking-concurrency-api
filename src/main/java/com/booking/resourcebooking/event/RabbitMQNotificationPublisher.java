package com.booking.resourcebooking.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ implementation of {@link NotificationPublisher}.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@Component
public class RabbitMQNotificationPublisher implements NotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQNotificationPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;
    private final String routingKey;

    public RabbitMQNotificationPublisher(@org.springframework.beans.factory.annotation.Autowired(required = false) RabbitTemplate rabbitTemplate,
                                        @Value("${messaging.rabbitmq.exchange:reservation.exchange}") String exchangeName,
                                        @Value("${messaging.rabbitmq.routing-key:reservation.confirmed}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
    }

    @Override
    public void sendReservationConfirmation(ReservationConfirmedEvent event) {
        if (rabbitTemplate == null) {
            log.info("RabbitMQ is not active in this profile. Simulated async dispatch for reservationId: {}", event.getReservationId());
            return;
        }
        try {
            log.info("Publishing async ReservationConfirmedEvent for reservationId: {} to exchange: {}",
                    event.getReservationId(), exchangeName);
            rabbitTemplate.convertAndSend(exchangeName, routingKey, event);
        } catch (Exception e) {
            log.error("Failed to publish ReservationConfirmedEvent for reservationId: {}. Error: {}",
                    event.getReservationId(), e.getMessage(), e);
        }
    }
}
