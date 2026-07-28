package com.booking.resourcebooking.reservation.service;

import com.booking.resourcebooking.exception.OverlappingReservationException;
import com.booking.resourcebooking.reservation.domain.Reservation;
import com.booking.resourcebooking.reservation.domain.ReservationRepository;
import com.booking.resourcebooking.reservation.domain.ReservationStatus;
import com.booking.resourcebooking.reservation.dto.CreateReservationRequest;
import com.booking.resourcebooking.resource.domain.Resource;
import com.booking.resourcebooking.resource.domain.ResourceRepository;
import com.booking.resourcebooking.user.domain.Role;
import com.booking.resourcebooking.user.domain.User;
import com.booking.resourcebooking.user.domain.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Mandatory Concurrency Control Test")
class ReservationConcurrencyTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private Resource testResource;
    private List<User> testUsers;

    private static final int CONCURRENT_THREADS = 10;

    @BeforeEach
    void setUp() {
        reservationRepository.deleteAll();
        resourceRepository.deleteAll();
        userRepository.deleteAll();

        // Create test resource
        testResource = new Resource();
        testResource.setName("Sala Concurrente A");
        testResource.setDescription("Testing room for concurrency collision tests");
        testResource.setCapacity(8);
        testResource.setLocation("Planta 1");
        testResource.setActive(true);
        testResource = resourceRepository.save(testResource);

        // Create 10 distinct users
        testUsers = new ArrayList<>();
        for (int i = 1; i <= CONCURRENT_THREADS; i++) {
            User user = new User();
            user.setEmail("user" + i + "@concurrencytest.com");
            user.setPassword("password123");
            user.setFullName("Concurrent User " + i);
            user.setRole(Role.ROLE_USER);
            testUsers.add(userRepository.save(user));
        }
    }

    @Test
    @DisplayName("N concurrent threads attempting to book exact same slot should result in exactly 1 success")
    void concurrentBooking_sameSlot_should_allowOnlyOneSuccess() throws InterruptedException {
        // Arrange: Exact same target slot
        LocalDateTime startTime = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endTime = startTime.plusHours(1);

        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_THREADS);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(CONCURRENT_THREADS);

        List<Future<String>> futures = new ArrayList<>();

        for (int i = 0; i < CONCURRENT_THREADS; i++) {
            final int index = i;
            futures.add(executor.submit(() -> {
                try {
                    startLatch.await(); // Wait for all threads to align at starting gate
                    CreateReservationRequest request = new CreateReservationRequest(
                            testResource.getId(), startTime, endTime
                    );
                    reservationService.createReservation(request, testUsers.get(index).getEmail());
                    return "SUCCESS";
                } catch (OverlappingReservationException | OptimisticLockingFailureException e) {
                    return "CONTROLLED_ERROR: " + e.getClass().getSimpleName();
                } catch (Exception e) {
                    return "UNEXPECTED_ERROR: " + e.getMessage();
                } finally {
                    finishLatch.countDown();
                }
            }));
        }

        // Act: Fire all 10 threads simultaneously!
        startLatch.countDown();
        finishLatch.await();
        executor.shutdown();

        // Assert results
        int successCount = 0;
        int controlledErrorCount = 0;

        for (Future<String> future : futures) {
            try {
                String result = future.get();
                if ("SUCCESS".equals(result)) {
                    successCount++;
                } else if (result.startsWith("CONTROLLED_ERROR")) {
                    controlledErrorCount++;
                }
            } catch (Exception e) {
                // Thread execution exception
            }
        }

        // Verify exactly 1 successful reservation was created in DB
        List<Reservation> dbReservations = reservationRepository.findOverlappingReservations(
                testResource.getId(), startTime, endTime, ReservationStatus.CONFIRMED
        );

        assertEquals(1, successCount, "Exactly 1 concurrent reservation request should succeed");
        assertEquals(CONCURRENT_THREADS - 1, controlledErrorCount, "Remaining N-1 requests should fail with controlled business/concurrency exceptions");
        assertEquals(1, dbReservations.size(), "Only 1 confirmed reservation should exist in database for the target slot");
    }
}
