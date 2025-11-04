package com.hashedin.huspark.controller;

import com.hashedin.huspark.dto.ApiResponse;
import com.hashedin.huspark.dto.ServiceOfferingRequest;
import com.hashedin.huspark.dto.ServiceOfferingResponse;
import com.hashedin.huspark.service.ServiceOfferingService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static com.hashedin.huspark.constants.AppConstants.*;

@RestController
@RequestMapping("/api")
public class ServiceOfferingController {

    private static final Logger logger = LoggerFactory.getLogger(ServiceOfferingController.class);

    @Autowired
    private ServiceOfferingService serviceOfferingService;

    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @PostMapping("/provider/services")
    public ResponseEntity<ApiResponse<ServiceOfferingResponse>> createServiceOffering(
            @Valid @RequestBody ServiceOfferingRequest request) {
        logger.info("Service provider creating service offering");
        ServiceOfferingResponse response = serviceOfferingService.createServiceOffering(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Service offering created successfully. Awaiting admin approval", response));
    }

    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @PutMapping("/provider/services/{id}")
    public ResponseEntity<ApiResponse<ServiceOfferingResponse>> updateServiceOffering(
            @PathVariable Long id,
            @Valid @RequestBody ServiceOfferingRequest request) {
        logger.info("Service provider updating service offering: {}", id);
        ServiceOfferingResponse response = serviceOfferingService.updateServiceOffering(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service offering updated successfully", response));
    }

    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @GetMapping("/provider/services")
    public ResponseEntity<ApiResponse<Page<ServiceOfferingResponse>>> getMyServiceOfferings(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Service provider fetching their service offerings");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceOfferingResponse> response = serviceOfferingService.getMyServiceOfferings(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service offerings fetched successfully", response));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/services/{id}/approve")
    public ResponseEntity<ApiResponse<Void>> approveServiceOffering(@PathVariable Long id) {
        logger.info("Admin approving service offering: {}", id);
        serviceOfferingService.approveServiceOffering(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service offering approved successfully"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/services/{id}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectServiceOffering(@PathVariable Long id) {
        logger.info("Admin rejecting service offering: {}", id);
        serviceOfferingService.rejectServiceOffering(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service offering rejected"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/services/pending")
    public ResponseEntity<ApiResponse<Page<ServiceOfferingResponse>>> getPendingServiceOfferings(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Admin fetching pending service offerings");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceOfferingResponse> response = serviceOfferingService.getPendingServiceOfferings(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Pending service offerings fetched successfully", response));
    }

    @GetMapping("/services/{id}")
    public ResponseEntity<ApiResponse<ServiceOfferingResponse>> getServiceOfferingById(@PathVariable Long id) {
        logger.info("Fetching service offering: {}", id);
        ServiceOfferingResponse response = serviceOfferingService.getServiceOfferingById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service offering fetched successfully", response));
    }

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<Page<ServiceOfferingResponse>>> getAllServiceOfferings(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Fetching all service offerings");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceOfferingResponse> response = serviceOfferingService.getAllServiceOfferings(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service offerings fetched successfully", response));
    }

    @GetMapping("/services/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<ServiceOfferingResponse>>> getServiceOfferingsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Fetching service offerings by category: {}", categoryId);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceOfferingResponse> response = serviceOfferingService.getServiceOfferingsByCategory(categoryId, pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service offerings fetched successfully", response));
    }

    @GetMapping("/services/provider/{providerId}")
    public ResponseEntity<ApiResponse<Page<ServiceOfferingResponse>>> getServiceOfferingsByProvider(
            @PathVariable Long providerId,
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Fetching service offerings by provider: {}", providerId);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceOfferingResponse> response = serviceOfferingService.getServiceOfferingsByProvider(providerId, pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service offerings fetched successfully", response));
    }
}