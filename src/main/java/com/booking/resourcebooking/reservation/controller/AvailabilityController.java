package com.booking.resourcebooking.reservation.controller;

import com.booking.resourcebooking.reservation.dto.AvailabilitySlotDto;
import com.booking.resourcebooking.reservation.service.AvailabilityChecker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller exposing endpoints for checking resource availability and occupied time slots.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/resources/{resourceId}/availability")
@Tag(name = "Availability", description = "Endpoints for querying resource availability and occupied slots")
@SecurityRequirement(name = "bearerAuth")
public class AvailabilityController {

    private final AvailabilityChecker availabilityChecker;

    public AvailabilityController(AvailabilityChecker availabilityChecker) {
        this.availabilityChecker = availabilityChecker;
    }

    @GetMapping
    @Operation(summary = "Get occupied slots for a resource", description = "Returns list of confirmed booking slots within the specified start and end date/time range")
    public ResponseEntity<List<AvailabilitySlotDto>> getOccupiedSlots(
            @PathVariable Long resourceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<AvailabilitySlotDto> slots = availabilityChecker.getOccupiedSlots(resourceId, start, end);
        return ResponseEntity.ok(slots);
    }
}
