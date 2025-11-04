package com.hashedin.huspark.dto;

import com.hashedin.huspark.model.ServiceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceOfferingResponse {

    private Long id;
    private Long serviceProviderId;
    private String providerName;
    private String companyName;
    private Long serviceCategoryId;
    private String categoryName;
    private String serviceName;
    private String description;
    private BigDecimal price;
    private Integer durationMinutes;
    private Boolean available;
    private ServiceStatus status;
    private Double averageRating;
    private Long totalReviews;
    private LocalDateTime createdAt;
}