package com.hashedin.huspark.dto;

import com.hashedin.huspark.model.ProviderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceProviderResponse {

    private Long id;
    private Long userId;
    private String userName;
    private String email;
    private String phone;
    private String companyName;
    private String description;
    private String certifications;
    private String serviceAreas;
    private ProviderStatus providerStatus;
    private Double averageRating;
    private Long totalReviews;
    private Long completedBookings;
    private LocalDateTime createdAt;
}