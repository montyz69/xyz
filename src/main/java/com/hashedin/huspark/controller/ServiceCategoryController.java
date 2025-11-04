package com.hashedin.huspark.controller;

import com.hashedin.huspark.dto.ApiResponse;
import com.hashedin.huspark.dto.ServiceCategoryRequest;
import com.hashedin.huspark.dto.ServiceCategoryResponse;
import com.hashedin.huspark.service.ServiceCategoryService;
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
public class ServiceCategoryController {

    private static final Logger logger = LoggerFactory.getLogger(ServiceCategoryController.class);

    @Autowired
    private ServiceCategoryService serviceCategoryService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/categories")
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> createCategory(
            @Valid @RequestBody ServiceCategoryRequest request) {
        logger.info("Admin creating service category: {}", request.getName());
        ServiceCategoryResponse response = serviceCategoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Service category created successfully", response));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/categories/{id}")
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody ServiceCategoryRequest request) {
        logger.info("Admin updating service category: {}", id);
        ServiceCategoryResponse response = serviceCategoryService.updateCategory(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service category updated successfully", response));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/categories/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        logger.info("Admin deleting service category: {}", id);
        serviceCategoryService.deleteCategory(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service category deleted successfully"));
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> getCategoryById(@PathVariable Long id) {
        logger.info("Fetching service category: {}", id);
        ServiceCategoryResponse response = serviceCategoryService.getCategoryById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service category fetched successfully", response));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<Page<ServiceCategoryResponse>>> getAllCategories(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Fetching all service categories");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceCategoryResponse> response = serviceCategoryService.getAllCategories(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service categories fetched successfully", response));
    }

    @GetMapping("/categories/active")
    public ResponseEntity<ApiResponse<Page<ServiceCategoryResponse>>> getActiveCategories(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Fetching active service categories");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceCategoryResponse> response = serviceCategoryService.getActiveCategories(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Active service categories fetched successfully", response));
    }
}