package com.hashedin.huspark.controller;

import com.hashedin.huspark.dto.ApiResponse;
import com.hashedin.huspark.service.ReportingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private static final Logger logger = LoggerFactory.getLogger(ReportingController.class);

    @Autowired
    private ReportingService reportingService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/system")
    public ResponseEntity<ApiResponse<ReportingService.SystemReport>> getSystemReport() {
        logger.info("Admin generating system report");
        ReportingService.SystemReport report = reportingService.generateSystemReport();
        return ResponseEntity.ok(new ApiResponse<>(true, "System report generated successfully", report));
    }

    @PreAuthorize("hasAnyRole('SERVICE_PROVIDER', 'ADMIN')")
    @GetMapping("/provider/{providerId}/earnings")
    public ResponseEntity<ApiResponse<ReportingService.ProviderEarningsReport>> getProviderEarnings(
            @PathVariable Long providerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        logger.info("Generating earnings report for provider: {}", providerId);
        ReportingService.ProviderEarningsReport report = reportingService.getProviderEarnings(
                providerId, startDate, endDate);
        return ResponseEntity.ok(new ApiResponse<>(true, "Earnings report generated successfully", report));
    }
}