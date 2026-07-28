package com.booking.resourcebooking.resource.service;

import com.booking.resourcebooking.exception.ResourceNotFoundException;
import com.booking.resourcebooking.resource.domain.Resource;
import com.booking.resourcebooking.resource.domain.ResourceRepository;
import com.booking.resourcebooking.resource.dto.CreateResourceRequest;
import com.booking.resourcebooking.resource.dto.ResourceResponseDto;
import com.booking.resourcebooking.resource.dto.UpdateResourceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business service managing reservable resources lifecycle (CRUD and status updates).
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    /**
     * Creates a new reservable resource.
     *
     * @param request resource creation details
     * @return DTO representation of created resource
     */
    @Transactional
    public ResourceResponseDto createResource(CreateResourceRequest request) {
        Resource resource = new Resource();
        resource.setName(request.getName());
        resource.setDescription(request.getDescription());
        resource.setCapacity(request.getCapacity());
        resource.setLocation(request.getLocation());
        resource.setActive(true);

        Resource saved = resourceRepository.save(resource);
        return ResourceResponseDto.fromEntity(saved);
    }

    /**
     * Retrieves paginated resources with optional active status and minimum capacity filters.
     *
     * @param active      active status filter
     * @param minCapacity minimum capacity threshold
     * @param pageable    pagination specification
     * @return Page of resource DTOs
     */
    @Transactional(readOnly = true)
    public Page<ResourceResponseDto> getResources(Boolean active, Integer minCapacity, Pageable pageable) {
        return resourceRepository.findAllFiltered(active, minCapacity, pageable)
                .map(ResourceResponseDto::fromEntity);
    }

    /**
     * Finds a resource entity by ID or throws ResourceNotFoundException.
     *
     * @param id resource ID
     * @return Resource entity
     */
    @Transactional(readOnly = true)
    public Resource getResourceEntityById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with ID: " + id));
    }

    /**
     * Retrieves a resource by ID.
     *
     * @param id resource ID
     * @return Resource DTO
     */
    @Transactional(readOnly = true)
    public ResourceResponseDto getResourceById(Long id) {
        Resource resource = getResourceEntityById(id);
        return ResourceResponseDto.fromEntity(resource);
    }

    /**
     * Updates an existing resource.
     *
     * @param id      resource ID
     * @param request update payload
     * @return updated Resource DTO
     */
    @Transactional
    public ResourceResponseDto updateResource(Long id, UpdateResourceRequest request) {
        Resource resource = getResourceEntityById(id);

        resource.setName(request.getName());
        resource.setDescription(request.getDescription());
        resource.setCapacity(request.getCapacity());
        resource.setLocation(request.getLocation());
        resource.setActive(request.getActive());

        Resource updated = resourceRepository.save(resource);
        return ResourceResponseDto.fromEntity(updated);
    }

    /**
     * Deactivates (soft deletes) a resource by setting active to false.
     *
     * @param id resource ID
     */
    @Transactional
    public void deactivateResource(Long id) {
        Resource resource = getResourceEntityById(id);
        resource.setActive(false);
        resourceRepository.save(resource);
    }
}
