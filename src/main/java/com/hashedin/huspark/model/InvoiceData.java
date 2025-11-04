package com.hashedin.huspark.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class InvoiceData {

    private Long providerId;
    private String providerName;
    private String companyName;
    private String email;
    private Long completedBookings;
    private BigDecimal totalEarnings;
    private LocalDateTime invoiceMonth;

    public InvoiceData() {
    }

    public InvoiceData(Long providerId, String providerName, String companyName, String email,
                       Long completedBookings, BigDecimal totalEarnings, LocalDateTime invoiceMonth) {
        this.providerId = providerId;
        this.providerName = providerName;
        this.companyName = companyName;
        this.email = email;
        this.completedBookings = completedBookings;
        this.totalEarnings = totalEarnings;
        this.invoiceMonth = invoiceMonth;
    }

    public Long getProviderId() {
        return providerId;
    }

    public void setProviderId(Long providerId) {
        this.providerId = providerId;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getCompletedBookings() {
        return completedBookings;
    }

    public void setCompletedBookings(Long completedBookings) {
        this.completedBookings = completedBookings;
    }

    public BigDecimal getTotalEarnings() {
        return totalEarnings;
    }

    public void setTotalEarnings(BigDecimal totalEarnings) {
        this.totalEarnings = totalEarnings;
    }

    public LocalDateTime getInvoiceMonth() {
        return invoiceMonth;
    }

    public void setInvoiceMonth(LocalDateTime invoiceMonth) {
        this.invoiceMonth = invoiceMonth;
    }
}