package com.booking.resourcebooking.reservation.service;

import com.booking.resourcebooking.event.NotificationPublisher;
import com.booking.resourcebooking.event.ReservationConfirmedEvent;
import com.booking.resourcebooking.exception.InvalidReservationTimeException;
import com.booking.resourcebooking.exception.OverlappingReservationException;
import com.booking.resourcebooking.exception.ResourceNotFoundException;
import com.booking.resourcebooking.exception.UnauthorizedAccessException;
import com.booking.resourcebooking.reservation.domain.Reservation;
import com.booking.resourcebooking.reservation.domain.ReservationRepository;
import com.booking.resourcebooking.reservation.domain.ReservationStatus;
import com.booking.resourcebooking.reservation.dto.CreateReservationRequest;
import com.booking.resourcebooking.reservation.dto.ReservationResponseDto;
import com.booking.resourcebooking.resource.domain.Resource;
import com.booking.resourcebooking.resource.service.ResourceService;
import com.booking.resourcebooking.user.domain.Role;
import com.booking.resourcebooking.user.domain.User;
import com.booking.resourcebooking.user.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service managing reservation creation, validation, cancellation, and async event dispatching.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@Service
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final ResourceService resourceService;
    private final UserRepository userRepository;
    private final AvailabilityChecker availabilityChecker;
    private final NotificationPublisher notificationPublisher;

    public ReservationService(ReservationRepository reservationRepository,
                              ResourceService resourceService,
                              UserRepository userRepository,
                              AvailabilityChecker availabilityChecker,
                              NotificationPublisher notificationPublisher) {
        this.reservationRepository = reservationRepository;
        this.resourceService = resourceService;
        this.userRepository = userRepository;
        this.availabilityChecker = availabilityChecker;
        this.notificationPublisher = notificationPublisher;
    }

    /**
     * Creates a new reservation for the current user after validating time parameters and overlap constraints.
     * Triggers asynchronous notification upon successful confirmation.
     *
     * @param request create request payload
     * @param userEmail email of authenticated user creating the reservation
     * @return ReservationResponseDto of created reservation
     */
    @Transactional
    public ReservationResponseDto createReservation(CreateReservationRequest request, String userEmail) {
        // Step 1: Validate date parameters
        ReservationValidator.validateReservationTime(request.getStartTime(), request.getEndTime());

        // Step 2: Fetch user and resource
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));

        Resource resource = resourceService.getResourceEntityById(request.getResourceId());

        if (!Boolean.TRUE.equals(resource.getActive())) {
            throw new InvalidReservationTimeException("Cannot reserve an inactive resource");
        }

        // Step 3: Check for slot overlap
        if (availabilityChecker.hasOverlap(resource.getId(), request.getStartTime(), request.getEndTime())) {
            throw new OverlappingReservationException("The requested time slot overlaps with an existing reservation for resource: " + resource.getName());
        }

        // Step 4: Touch/Increment resource version counter to enforce optimistic lock collision detection across concurrent requests
        resource.setVersion(resource.getVersion() + 1);

        // Step 5: Save reservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setResource(resource);
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setStatus(ReservationStatus.CONFIRMED);

        Reservation saved = reservationRepository.save(reservation);

        // Step 6: Publish async confirmation event
        ReservationConfirmedEvent event = new ReservationConfirmedEvent(
                saved.getId(),
                user.getId(),
                user.getEmail(),
                resource.getName(),
                saved.getStartTime(),
                saved.getEndTime()
        );
        notificationPublisher.sendReservationConfirmation(event);

        log.info("Reservation successfully confirmed with ID: {} for user: {}", saved.getId(), user.getEmail());
        return ReservationResponseDto.fromEntity(saved);
    }

    /**
     * Cancels an existing reservation if cancellation policy rules (>= 2h ahead) and authority are satisfied.
     *
     * @param reservationId reservation ID to cancel
     * @param requestingEmail email of user performing cancellation
     */
    @Transactional
    public ReservationResponseDto cancelReservation(Long reservationId, String requestingEmail) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        User requestingUser = userRepository.findByEmail(requestingEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + requestingEmail));

        // Ownership or ADMIN authority check
        boolean isOwner = reservation.getUser().getId().equals(requestingUser.getId());
        boolean isAdmin = requestingUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedAccessException("You are not authorized to cancel this reservation");
        }

        // Validate cancellation policy (unless ADMIN explicitly overrides)
        if (!isAdmin) {
            ReservationValidator.validateCancellationEligibility(reservation);
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updated = reservationRepository.save(reservation);

        log.info("Reservation ID {} successfully cancelled by user {}", reservationId, requestingEmail);
        return ReservationResponseDto.fromEntity(updated);
    }

    /**
     * Lists reservations for a specific user with pagination.
     *
     * @param userEmail user email
     * @param pageable  pagination parameters
     * @return Page of ReservationResponseDto
     */
    @Transactional(readOnly = true)
    public Page<ReservationResponseDto> getMyReservations(String userEmail, Pageable pageable) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
        return reservationRepository.findByUserIdOrderByStartTimeDesc(user.getId(), pageable)
                .map(ReservationResponseDto::fromEntity);
    }

    /**
     * Lists all reservations in the system with optional filters (ADMIN view).
     *
     * @param resourceId optional resource filter
     * @param userId     optional user filter
     * @param status     optional status filter
     * @param pageable   pagination parameters
     * @return Page of ReservationResponseDto
     */
    @Transactional(readOnly = true)
    public Page<ReservationResponseDto> getAllReservations(Long resourceId, Long userId, ReservationStatus status, Pageable pageable) {
        return reservationRepository.findAllFiltered(resourceId, userId, status, pageable)
                .map(ReservationResponseDto::fromEntity);
    }

    /**
     * Gets reservation details by ID with ownership/admin verification.
     *
     * @param reservationId   reservation ID
     * @param requestingEmail user email requesting details
     * @return ReservationResponseDto
     */
    @Transactional(readOnly = true)
    public ReservationResponseDto getReservationById(Long reservationId, String requestingEmail) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        User requestingUser = userRepository.findByEmail(requestingEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + requestingEmail));

        boolean isOwner = reservation.getUser().getId().equals(requestingUser.getId());
        boolean isAdmin = requestingUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedAccessException("You are not authorized to view this reservation");
        }

        return ReservationResponseDto.fromEntity(reservation);
    }
}
