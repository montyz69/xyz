package com.hashedin.huspark.service;

import com.hashedin.huspark.model.*;
import com.hashedin.huspark.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduledTasksServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ScheduledTasksService scheduledTasksService;

    private Booking expiredBooking;

    @BeforeEach
    void setUp() {
        User customer = new User();
        customer.setId(1L);
        customer.setEmail("customer@example.com");

        User providerUser = new User();
        providerUser.setId(2L);

        ServiceProvider provider = new ServiceProvider();
        provider.setId(1L);
        provider.setUser(providerUser);

        ServiceCategory category = new ServiceCategory();
        category.setId(1L);

        ServiceOffering offering = new ServiceOffering();
        offering.setId(1L);
        offering.setServiceProvider(provider);
        offering.setServiceCategory(category);
        offering.setServiceName("Test Service");

        expiredBooking = new Booking();
        expiredBooking.setId(1L);
        expiredBooking.setCustomer(customer);
        expiredBooking.setServiceOffering(offering);
        expiredBooking.setScheduledTime(LocalDateTime.now().minusDays(2));
        expiredBooking.setStatus(BookingStatus.PENDING);
        expiredBooking.setTotalAmount(new BigDecimal("100.00"));
    }

    @Test
    void testCancelExpiredPendingBookings_WithExpiredBookings() {
        when(bookingRepository.findExpiredBookings(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(expiredBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(expiredBooking);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());

        assertDoesNotThrow(() -> {
            scheduledTasksService.cancelExpiredPendingBookings();
        });

        verify(bookingRepository).save(any(Booking.class));
        verify(auditService).logAction(anyString(), any(), any(), anyString());
    }

    @Test
    void testCancelExpiredPendingBookings_NoExpiredBookings() {
        when(bookingRepository.findExpiredBookings(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> {
            scheduledTasksService.cancelExpiredPendingBookings();
        });

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void testSendDailyReminders() {
        Booking upcomingBooking = new Booking();
        upcomingBooking.setId(2L);
        upcomingBooking.setStatus(BookingStatus.CONFIRMED);
        upcomingBooking.setScheduledTime(LocalDateTime.now().plusDays(1).withHour(10));

        User customer = new User();
        customer.setEmail("customer@example.com");
        upcomingBooking.setCustomer(customer);

        ServiceProvider provider = new ServiceProvider();
        User providerUser = new User();
        provider.setUser(providerUser);

        ServiceCategory category = new ServiceCategory();
        ServiceOffering offering = new ServiceOffering();
        offering.setServiceProvider(provider);
        offering.setServiceCategory(category);
        upcomingBooking.setServiceOffering(offering);

        when(bookingRepository.findAll()).thenReturn(Arrays.asList(upcomingBooking));
        doNothing().when(notificationService).sendBookingReminder(any(Booking.class));

        assertDoesNotThrow(() -> {
            scheduledTasksService.sendDailyReminders();
        });
    }

    @Test
    void testSendDailyReminders_NoUpcomingBookings() {
        when(bookingRepository.findAll()).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> {
            scheduledTasksService.sendDailyReminders();
        });

        verify(notificationService, never()).sendBookingReminder(any(Booking.class));
    }

    @Test
    void testArchiveOldData() {
        assertDoesNotThrow(() -> {
            scheduledTasksService.archiveOldData();
        });
    }

    @Test
    void testCancelExpiredPendingBookings_MultipleBookings() {
        Booking booking2 = new Booking();
        booking2.setId(2L);
        booking2.setCustomer(expiredBooking.getCustomer());
        booking2.setServiceOffering(expiredBooking.getServiceOffering());
        booking2.setScheduledTime(LocalDateTime.now().minusDays(3));
        booking2.setStatus(BookingStatus.PENDING);

        when(bookingRepository.findExpiredBookings(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(expiredBooking, booking2));
        when(bookingRepository.save(any(Booking.class))).thenReturn(expiredBooking);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());

        assertDoesNotThrow(() -> {
            scheduledTasksService.cancelExpiredPendingBookings();
        });

        verify(bookingRepository, times(2)).save(any(Booking.class));
        verify(auditService, times(2)).logAction(anyString(), any(), any(), anyString());
    }
}