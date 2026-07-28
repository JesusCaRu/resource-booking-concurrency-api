package com.booking.resourcebooking.reservation.domain;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository interface for managing {@link Reservation} entity persistence.
 * Implements overlap verification queries and optional pessimistic locking methods for comparison.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Checks if any confirmed reservation exists for a resource overlapping the given time range.
     * Two intervals [A_start, A_end) and [B_start, B_end) overlap iff A_start < B_end AND A_end > B_start.
     *
     * @param resourceId the ID of the target resource
     * @param startTime  the requested start date/time
     * @param endTime    the requested end date/time
     * @param status     the status filter (usually CONFIRMED)
     * @return true if an overlapping confirmed reservation exists, false otherwise
     */
    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
           "WHERE r.resource.id = :resourceId " +
           "AND r.status = :status " +
           "AND r.startTime < :endTime " +
           "AND r.endTime > :startTime")
    boolean existsOverlappingReservation(@Param("resourceId") Long resourceId,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime,
                                         @Param("status") ReservationStatus status);

    /**
     * Retrieves all active/confirmed reservations for a resource within a date range to check availability.
     *
     * @param resourceId the resource ID
     * @param start      the start range
     * @param end        the end range
     * @param status     the reservation status (CONFIRMED)
     * @return list of overlapping or contained reservations
     */
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.resource.id = :resourceId " +
           "AND r.status = :status " +
           "AND r.startTime < :end " +
           "AND r.endTime > :start " +
           "ORDER BY r.startTime ASC")
    List<Reservation> findOverlappingReservations(@Param("resourceId") Long resourceId,
                                                  @Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end,
                                                  @Param("status") ReservationStatus status);

    /**
     * Finds reservations made by a specific user with pagination support.
     *
     * @param userId   the user ID
     * @param pageable pagination parameters
     * @return Page of User reservations
     */
    Page<Reservation> findByUserIdOrderByStartTimeDesc(Long userId, Pageable pageable);

    /**
     * Filters all reservations with optional resource, user, and status filters (ADMIN view).
     *
     * @param resourceId optional resource filter
     * @param userId     optional user filter
     * @param status     optional status filter
     * @param pageable   pagination parameters
     * @return Page of matching reservations
     */
    @Query("SELECT r FROM Reservation r " +
           "WHERE (:resourceId IS NULL OR r.resource.id = :resourceId) " +
           "AND (:userId IS NULL OR r.user.id = :userId) " +
           "AND (:status IS NULL OR r.status = :status) " +
           "ORDER BY r.startTime DESC")
    Page<Reservation> findAllFiltered(@Param("resourceId") Long resourceId,
                                      @Param("userId") Long userId,
                                      @Param("status") ReservationStatus status,
                                      Pageable pageable);

    /**
     * Pessimistic write lock query demo method (FOR UPDATE).
     * Documented in README as an alternative locking strategy under heavy contention.
     *
     * @param id reservation ID
     * @return Optional containing locked Reservation
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.id = :id")
    Optional<Reservation> findByIdWithPessimisticLock(@Param("id") Long id);
}
