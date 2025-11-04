package com.hashedin.huspark.controller;

import com.hashedin.huspark.dto.ApiResponse;
import com.hashedin.huspark.dto.ServiceProviderResponse;
import com.hashedin.huspark.dto.UserResponse;
import com.hashedin.huspark.model.AuditLog;
import com.hashedin.huspark.model.UserRole;
import com.hashedin.huspark.service.AdminService;
import com.hashedin.huspark.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static com.hashedin.huspark.constants.AppConstants.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminService adminService;

    @Autowired
    private AuditService auditService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminService.DashboardStats>> getDashboardStats() {
        logger.info("Admin fetching dashboard statistics");
        AdminService.DashboardStats stats = adminService.getDashboardStats();
        return ResponseEntity.ok(new ApiResponse<>(true, "Dashboard statistics fetched successfully", stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Admin fetching all users");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserResponse> response = adminService.getAllUsers(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Users fetched successfully", response));
    }

    @GetMapping("/users/role/{role}")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsersByRole(
            @PathVariable UserRole role,
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Admin fetching users by role: {}", role);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserResponse> response = adminService.getUsersByRole(role, pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Users fetched successfully", response));
    }

    @PostMapping("/users/{userId}/block")
    public ResponseEntity<ApiResponse<UserResponse>> blockUser(@PathVariable Long userId) {
        logger.info("Admin blocking user: {}", userId);
        UserResponse response = adminService.blockUser(userId);
        return ResponseEntity.ok(new ApiResponse<>(true, "User blocked successfully", response));
    }

    @PostMapping("/users/{userId}/unblock")
    public ResponseEntity<ApiResponse<UserResponse>> unblockUser(@PathVariable Long userId) {
        logger.info("Admin unblocking user: {}", userId);
        UserResponse response = adminService.unblockUser(userId);
        return ResponseEntity.ok(new ApiResponse<>(true, "User unblocked successfully", response));
    }

    @GetMapping("/providers")
    public ResponseEntity<ApiResponse<Page<ServiceProviderResponse>>> getAllProviders(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Admin fetching all service providers");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceProviderResponse> response = adminService.getAllProviders(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service providers fetched successfully", response));
    }

    @GetMapping("/providers/pending")
    public ResponseEntity<ApiResponse<Page<ServiceProviderResponse>>> getPendingProviders(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Admin fetching pending service providers");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ServiceProviderResponse> response = adminService.getPendingProviders(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Pending service providers fetched successfully", response));
    }

    @PostMapping("/providers/{providerId}/approve")
    public ResponseEntity<ApiResponse<ServiceProviderResponse>> approveProvider(@PathVariable Long providerId) {
        logger.info("Admin approving service provider: {}", providerId);
        ServiceProviderResponse response = adminService.approveProvider(providerId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service provider approved successfully", response));
    }

    @PostMapping("/providers/{providerId}/reject")
    public ResponseEntity<ApiResponse<ServiceProviderResponse>> rejectProvider(@PathVariable Long providerId) {
        logger.info("Admin rejecting service provider: {}", providerId);
        ServiceProviderResponse response = adminService.rejectProvider(providerId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service provider rejected", response));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAllAuditLogs(
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Admin fetching all audit logs");
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AuditLog> response = auditService.getAllAuditLogs(pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Audit logs fetched successfully", response));
    }

    @GetMapping("/audit-logs/user/{userId}")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Admin fetching audit logs for user: {}", userId);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AuditLog> response = auditService.getAuditLogsByUserId(userId, pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Audit logs fetched successfully", response));
    }

    @GetMapping("/audit-logs/provider/{providerId}")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogsByProviderId(
            @PathVariable Long providerId,
            @RequestParam(defaultValue = DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {
        logger.info("Admin fetching audit logs for provider: {}", providerId);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AuditLog> response = auditService.getAuditLogsByServiceProviderId(providerId, pageable);
        return ResponseEntity.ok(new ApiResponse<>(true, "Audit logs fetched successfully", response));
    }
}