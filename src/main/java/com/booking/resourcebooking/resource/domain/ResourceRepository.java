package com.booking.resourcebooking.resource.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository interface for managing {@link Resource} entity persistence.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {

    /**
     * Filters resources by active status and minimum capacity with pagination support.
     *
     * @param active      if true, returns only active resources; if null, ignores active filter
     * @param minCapacity minimum capacity threshold; if null, ignores capacity filter
     * @param pageable    pagination parameters
     * @return a Page of Resource entities matching criteria
     */
    @Query("SELECT r FROM Resource r WHERE " +
           "(:active IS NULL OR r.active = :active) AND " +
           "(:minCapacity IS NULL OR r.capacity >= :minCapacity)")
    Page<Resource> findAllFiltered(@Param("active") Boolean active,
                                   @Param("minCapacity") Integer minCapacity,
                                   Pageable pageable);
}
