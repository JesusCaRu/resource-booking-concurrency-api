package com.booking.resourcebooking.resource.controller;

import com.booking.resourcebooking.resource.dto.CreateResourceRequest;
import com.booking.resourcebooking.resource.dto.ResourceResponseDto;
import com.booking.resourcebooking.resource.dto.UpdateResourceRequest;
import com.booking.resourcebooking.resource.service.ResourceService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for managing reservable resources (meeting rooms, equipment).
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/resources")
@Tag(name = "Resources", description = "Endpoints for managing reservable resources (Admin CRUD, public listing)")
@SecurityRequirement(name = "bearerAuth")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Create a new resource (ADMIN only)", description = "Registers a new reservable resource in the system")
    public ResponseEntity<ResourceResponseDto> createResource(@Valid @RequestBody CreateResourceRequest request) {
        ResourceResponseDto response = resourceService.createResource(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List resources", description = "Retrieves paginated resources with optional active status and minimum capacity filters")
    public ResponseEntity<Page<ResourceResponseDto>> getResources(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Integer minCapacity,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<ResourceResponseDto> response = resourceService.getResources(active, minCapacity, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get resource details by ID", description = "Fetches detailed information for a specific resource")
    public ResponseEntity<ResourceResponseDto> getResourceById(@PathVariable Long id) {
        ResourceResponseDto response = resourceService.getResourceById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Update resource (ADMIN only)", description = "Updates details of an existing resource")
    public ResponseEntity<ResourceResponseDto> updateResource(
            @PathVariable Long id,
            @Valid @RequestBody UpdateResourceRequest request) {
        ResourceResponseDto response = resourceService.updateResource(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Deactivate resource (ADMIN only)", description = "Soft deletes a resource by marking it inactive")
    public ResponseEntity<Void> deactivateResource(@PathVariable Long id) {
        resourceService.deactivateResource(id);
        return ResponseEntity.noContent().build();
    }
}
