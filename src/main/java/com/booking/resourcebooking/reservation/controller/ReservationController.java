package com.booking.resourcebooking.reservation.controller;

import com.booking.resourcebooking.reservation.domain.ReservationStatus;
import com.booking.resourcebooking.reservation.dto.CreateReservationRequest;
import com.booking.resourcebooking.reservation.dto.ReservationResponseDto;
import com.booking.resourcebooking.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller exposing REST endpoints for managing user and admin reservations.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/reservations")
@Tag(name = "Reservations", description = "Endpoints for creating, querying, and cancelling reservations")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @Operation(summary = "Create a reservation", description = "Creates a new reservation for the current user. Validates non-overlap and optimistic concurrency.")
    public ResponseEntity<ReservationResponseDto> createReservation(
            @Valid @RequestBody CreateReservationRequest request,
            Authentication authentication) {
        ReservationResponseDto response = reservationService.createReservation(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    @Operation(summary = "List current user reservations", description = "Retrieves paginated list of reservations made by the authenticated user")
    public ResponseEntity<Page<ReservationResponseDto>> getMyReservations(
            Authentication authentication,
            @ParameterObject @PageableDefault(size = 10, sort = "startTime") Pageable pageable) {
        Page<ReservationResponseDto> response = reservationService.getMyReservations(authentication.getName(), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "List all reservations (ADMIN only)", description = "Retrieves paginated list of all reservations in the system with optional filters")
    public ResponseEntity<Page<ReservationResponseDto>> getAllReservations(
            @RequestParam(required = false) Long resourceId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) ReservationStatus status,
            @ParameterObject @PageableDefault(size = 10, sort = "startTime") Pageable pageable) {
        Page<ReservationResponseDto> response = reservationService.getAllReservations(resourceId, userId, status, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get reservation details", description = "Fetches reservation details (accessible by owner or ADMIN)")
    public ResponseEntity<ReservationResponseDto> getReservationById(
            @PathVariable Long id,
            Authentication authentication) {
        ReservationResponseDto response = reservationService.getReservationById(id, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a reservation", description = "Cancels a reservation. Validates cancellation policy (minimum 2 hours in advance notice for users).")
    public ResponseEntity<ReservationResponseDto> cancelReservation(
            @PathVariable Long id,
            Authentication authentication) {
        ReservationResponseDto response = reservationService.cancelReservation(id, authentication.getName());
        return ResponseEntity.ok(response);
    }
}
