package com.hashedin.huspark.service;

import com.hashedin.huspark.model.BookingStatus;
import com.hashedin.huspark.model.UserRole;
import com.hashedin.huspark.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ReportingService {

    private static final Logger logger = LoggerFactory.getLogger(ReportingService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ServiceOfferingRepository serviceOfferingRepository;

    public SystemReport generateSystemReport() {
        logger.info("Generating system report");

        SystemReport report = new SystemReport();
        report.setTotalUsers(userRepository.count());
        report.setTotalCustomers(userRepository.findByRole(UserRole.CUSTOMER, Pageable.unpaged()).getTotalElements());
        report.setTotalProviders(serviceProviderRepository.count());
        report.setTotalServiceOfferings(serviceOfferingRepository.count());
        report.setTotalBookings(bookingRepository.count());
        report.setCompletedBookings(bookingRepository.findByStatus(BookingStatus.COMPLETED, Pageable.unpaged()).getTotalElements());
        report.setCancelledBookings(bookingRepository.findByStatus(BookingStatus.CANCELLED, Pageable.unpaged()).getTotalElements());
        report.setGeneratedAt(LocalDateTime.now());

        logger.info("System report generated successfully");
        return report;
    }

    public ProviderEarningsReport getProviderEarnings(Long providerId, LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Generating earnings report for provider: {}", providerId);

        BigDecimal totalEarnings = paymentRepository.getTotalEarningsByProviderAndDateRange(
                providerId, startDate, endDate);

        Long completedBookings = bookingRepository.countCompletedBookingsByProviderId(providerId);

        ProviderEarningsReport report = new ProviderEarningsReport();
        report.setProviderId(providerId);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalEarnings(totalEarnings != null ? totalEarnings : BigDecimal.ZERO);
        report.setCompletedBookings(completedBookings);
        report.setGeneratedAt(LocalDateTime.now());

        logger.info("Provider earnings report generated successfully");
        return report;
    }

    public static class SystemReport {
        private Long totalUsers;
        private Long totalCustomers;
        private Long totalProviders;
        private Long totalServiceOfferings;
        private Long totalBookings;
        private Long completedBookings;
        private Long cancelledBookings;
        private LocalDateTime generatedAt;

        public Long getTotalUsers() {
            return totalUsers;
        }

        public void setTotalUsers(Long totalUsers) {
            this.totalUsers = totalUsers;
        }

        public Long getTotalCustomers() {
            return totalCustomers;
        }

        public void setTotalCustomers(Long totalCustomers) {
            this.totalCustomers = totalCustomers;
        }

        public Long getTotalProviders() {
            return totalProviders;
        }

        public void setTotalProviders(Long totalProviders) {
            this.totalProviders = totalProviders;
        }

        public Long getTotalServiceOfferings() {
            return totalServiceOfferings;
        }

        public void setTotalServiceOfferings(Long totalServiceOfferings) {
            this.totalServiceOfferings = totalServiceOfferings;
        }

        public Long getTotalBookings() {
            return totalBookings;
        }

        public void setTotalBookings(Long totalBookings) {
            this.totalBookings = totalBookings;
        }

        public Long getCompletedBookings() {
            return completedBookings;
        }

        public void setCompletedBookings(Long completedBookings) {
            this.completedBookings = completedBookings;
        }

        public Long getCancelledBookings() {
            return cancelledBookings;
        }

        public void setCancelledBookings(Long cancelledBookings) {
            this.cancelledBookings = cancelledBookings;
        }

        public LocalDateTime getGeneratedAt() {
            return generatedAt;
        }

        public void setGeneratedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
        }
    }

    public static class ProviderEarningsReport {
        private Long providerId;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private BigDecimal totalEarnings;
        private Long completedBookings;
        private LocalDateTime generatedAt;

        public Long getProviderId() {
            return providerId;
        }

        public void setProviderId(Long providerId) {
            this.providerId = providerId;
        }

        public LocalDateTime getStartDate() {
            return startDate;
        }

        public void setStartDate(LocalDateTime startDate) {
            this.startDate = startDate;
        }

        public LocalDateTime getEndDate() {
            return endDate;
        }

        public void setEndDate(LocalDateTime endDate) {
            this.endDate = endDate;
        }

        public BigDecimal getTotalEarnings() {
            return totalEarnings;
        }

        public void setTotalEarnings(BigDecimal totalEarnings) {
            this.totalEarnings = totalEarnings;
        }

        public Long getCompletedBookings() {
            return completedBookings;
        }

        public void setCompletedBookings(Long completedBookings) {
            this.completedBookings = completedBookings;
        }

        public LocalDateTime getGeneratedAt() {
            return generatedAt;
        }

        public void setGeneratedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
        }
    }
}