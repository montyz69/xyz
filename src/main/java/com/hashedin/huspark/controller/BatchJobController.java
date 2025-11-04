package com.hashedin.huspark.controller;

import com.hashedin.huspark.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/batch")
@PreAuthorize("hasRole('ADMIN')")
public class BatchJobController {

    private static final Logger logger = LoggerFactory.getLogger(BatchJobController.class);

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job monthlyInvoiceJob;

    @PostMapping("/invoices/run")
    public ResponseEntity<ApiResponse<String>> runMonthlyInvoiceJob() {
        try {
            logger.info("Admin triggering monthly invoice job");

            JobParameters params = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();

            jobLauncher.run(monthlyInvoiceJob, params);

            logger.info("Monthly invoice job completed successfully");
            return ResponseEntity.ok(new ApiResponse<>(true,
                    "Monthly invoice job executed successfully", "Job completed"));
        } catch (Exception e) {
            logger.error("Failed to run monthly invoice job: {}", e.getMessage(), e);
            return ResponseEntity.ok(new ApiResponse<>(false,
                    "Failed to execute monthly invoice job: " + e.getMessage(), null));
        }
    }
}