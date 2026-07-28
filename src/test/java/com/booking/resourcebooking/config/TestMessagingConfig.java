package com.booking.resourcebooking.config;

import com.booking.resourcebooking.event.NotificationPublisher;
import org.mockito.Mockito;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/**
 * Test configuration providing mock beans for RabbitMQ infrastructure when running unit/integration tests.
 */
@TestConfiguration
@Profile("test")
public class TestMessagingConfig {

    @Bean
    @Primary
    public RabbitTemplate rabbitTemplate() {
        return Mockito.mock(RabbitTemplate.class);
    }

    @Bean
    @Primary
    public NotificationPublisher notificationPublisher() {
        return Mockito.mock(NotificationPublisher.class);
    }
}
