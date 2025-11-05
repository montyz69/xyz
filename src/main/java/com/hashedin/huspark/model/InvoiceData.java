package com.hashedin.huspark.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceData {

    private Long providerId;
    private String providerName;
    private String companyName;
    private String email;
    private Long completedBookings;
    private BigDecimal totalEarnings;
    private LocalDateTime invoiceMonth;

}