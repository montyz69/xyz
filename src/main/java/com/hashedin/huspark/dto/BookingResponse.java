package com.hashedin.huspark.dto;

import com.hashedin.huspark.model.BookingStatus;
import com.hashedin.huspark.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long serviceOfferingId;
    private String serviceName;
    private String providerName;
    private String companyName;
    private LocalDateTime scheduledTime;
    private String serviceAddress;
    private BookingStatus status;
    private BigDecimal totalAmount;
    private PaymentStatus paymentStatus;
    private String notes;
    private LocalDateTime createdAt;
}