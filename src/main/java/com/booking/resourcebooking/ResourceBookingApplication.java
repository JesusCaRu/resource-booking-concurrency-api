package com.booking.resourcebooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Resource Booking API Application.
 * Configures Spring Boot auto-configuration, component scanning, and application startup.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@SpringBootApplication
public class ResourceBookingApplication {

    /**
     * Launches the Spring Boot application.
     *
     * @param args command-line arguments passed during startup
     */
    public static void main(String[] args) {
        SpringApplication.run(ResourceBookingApplication.class, args);
    }
}
