package com.booking.resourcebooking.reservation.service;

import com.booking.resourcebooking.event.NotificationPublisher;
import com.booking.resourcebooking.event.ReservationConfirmedEvent;
import com.booking.resourcebooking.exception.OverlappingReservationException;
import com.booking.resourcebooking.exception.ResourceNotFoundException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReservationService Unit Tests")
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ResourceService resourceService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AvailabilityChecker availabilityChecker;

    @Mock
    private NotificationPublisher notificationPublisher;

    @InjectMocks
    private ReservationService reservationService;

    private User testUser;
    private Resource testResource;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "john@booking.com", "encodedPassword", "John Doe", Role.ROLE_USER);
        testResource = new Resource(10L, "Sala Olympus", "Executive Room", 10, "Floor 3", true);
    }

    @Test
    @DisplayName("createReservation should succeed and publish event when valid and no overlap")
    void createReservation_should_succeed_when_validAndNoOverlap() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);
        CreateReservationRequest request = new CreateReservationRequest(10L, start, end);

        when(userRepository.findByEmail("john@booking.com")).thenReturn(Optional.of(testUser));
        when(resourceService.getResourceEntityById(10L)).thenReturn(testResource);
        when(availabilityChecker.hasOverlap(10L, start, end)).thenReturn(false);

        Reservation savedReservation = new Reservation(100L, testUser, testResource, start, end, ReservationStatus.CONFIRMED);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        ReservationResponseDto response = reservationService.createReservation(request, "john@booking.com");

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Sala Olympus", response.getResourceName());
        assertEquals(ReservationStatus.CONFIRMED, response.getStatus());

        verify(notificationPublisher).sendReservationConfirmation(any(ReservationConfirmedEvent.class));
    }

    @Test
    @DisplayName("createReservation should throw OverlappingReservationException when slot is already booked")
    void createReservation_should_throwException_when_slotIsOccupied() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);
        CreateReservationRequest request = new CreateReservationRequest(10L, start, end);

        when(userRepository.findByEmail("john@booking.com")).thenReturn(Optional.of(testUser));
        when(resourceService.getResourceEntityById(10L)).thenReturn(testResource);
        when(availabilityChecker.hasOverlap(10L, start, end)).thenReturn(true);

        assertThrows(OverlappingReservationException.class,
                () -> reservationService.createReservation(request, "john@booking.com"));

        verify(reservationRepository, never()).save(any());
        verify(notificationPublisher, never()).sendReservationConfirmation(any());
    }

    @Test
    @DisplayName("cancelReservation should succeed when cancelled by owner > 2h ahead")
    void cancelReservation_should_succeed_when_cancelledByOwnerEligible() {
        LocalDateTime start = LocalDateTime.now().plusHours(5);
        LocalDateTime end = start.plusHours(1);
        Reservation reservation = new Reservation(50L, testUser, testResource, start, end, ReservationStatus.CONFIRMED);

        when(reservationRepository.findById(50L)).thenReturn(Optional.of(reservation));
        when(userRepository.findByEmail("john@booking.com")).thenReturn(Optional.of(testUser));

        Reservation updatedReservation = new Reservation(50L, testUser, testResource, start, end, ReservationStatus.CANCELLED);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(updatedReservation);

        ReservationResponseDto response = reservationService.cancelReservation(50L, "john@booking.com");

        assertEquals(ReservationStatus.CANCELLED, response.getStatus());
    }
}
