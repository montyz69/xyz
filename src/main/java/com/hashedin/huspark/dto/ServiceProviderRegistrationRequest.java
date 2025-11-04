package com.hashedin.huspark.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceProviderRegistrationRequest {

    @NotBlank(message = "Company name is required")
    private String companyName;

    private String description;

    private String certifications;

    @NotBlank(message = "Service areas are required")
    private String serviceAreas;
}