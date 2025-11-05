package com.hashedin.huspark.service;

import com.hashedin.huspark.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @InjectMocks
    private NotificationService notificationService;

    private Booking booking;
    private User customer;
    private ServiceProvider provider;

    @BeforeEach
    void setUp() {
        customer = new User();
        customer.setId(1L);
        customer.setName("John Customer");
        customer.setEmail("customer@example.com");

        User providerUser = new User();
        providerUser.setId(2L);
        providerUser.setEmail("provider@example.com");

        provider = new ServiceProvider();
        provider.setId(1L);
        provider.setUser(providerUser);
        provider.setCompanyName("Test Company");

        ServiceCategory category = new ServiceCategory();
        category.setId(1L);

        ServiceOffering offering = new ServiceOffering();
        offering.setId(1L);
        offering.setServiceProvider(provider);
        offering.setServiceCategory(category);
        offering.setServiceName("Test Service");
        offering.setPrice(new BigDecimal("100.00"));

        booking = new Booking();
        booking.setId(1L);
        booking.setCustomer(customer);
        booking.setServiceOffering(offering);
        booking.setScheduledTime(LocalDateTime.now().plusDays(1));
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalAmount(new BigDecimal("100.00"));
    }

    @Test
    void testSendBookingConfirmation() {
        assertDoesNotThrow(() -> {
            notificationService.sendBookingConfirmation(booking);
        });
    }

    @Test
    void testSendBookingStatusUpdate() {
        assertDoesNotThrow(() -> {
            notificationService.sendBookingStatusUpdate(booking);
        });
    }

    @Test
    void testSendBookingCancellation() {
        assertDoesNotThrow(() -> {
            notificationService.sendBookingCancellation(booking);
        });
    }

    @Test
    void testSendBookingReminder() {
        assertDoesNotThrow(() -> {
            notificationService.sendBookingReminder(booking);
        });
    }

    @Test
    void testSendPaymentConfirmation() {
        assertDoesNotThrow(() -> {
            notificationService.sendPaymentConfirmation(booking, "TXN-123");
        });
    }

    @Test
    void testSendProviderApproval() {
        assertDoesNotThrow(() -> {
            notificationService.sendProviderApproval(1L, "provider@example.com", "Test Company");
        });
    }

    @Test
    void testSendProviderRejection() {
        assertDoesNotThrow(() -> {
            notificationService.sendProviderRejection(1L, "provider@example.com", "Test Company");
        });
    }

    @Test
    void testSendServiceApproval() {
        assertDoesNotThrow(() -> {
            notificationService.sendServiceApproval("provider@example.com", "Test Service");
        });
    }

    @Test
    void testSendServiceRejection() {
        assertDoesNotThrow(() -> {
            notificationService.sendServiceRejection("provider@example.com", "Test Service");
        });
    }
}