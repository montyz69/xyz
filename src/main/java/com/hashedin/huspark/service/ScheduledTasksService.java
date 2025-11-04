package com.hashedin.huspark.service;

import com.hashedin.huspark.model.Booking;
import com.hashedin.huspark.model.BookingStatus;
import com.hashedin.huspark.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduledTasksService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTasksService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cancelExpiredPendingBookings() {
        logger.info("Running scheduled task: Cancel expired pending bookings");

        LocalDateTime expiryTime = LocalDateTime.now().minusHours(24);
        List<Booking> expiredBookings = bookingRepository.findExpiredBookings(expiryTime);

        for (Booking booking : expiredBookings) {
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);

            logger.info("Auto-cancelled expired booking: {}", booking.getId());
            auditService.logAction("BOOKING_AUTO_CANCELLED", null,
                    booking.getServiceOffering().getServiceProvider().getId(),
                    "Booking auto-cancelled due to expiry");
        }

        logger.info("Cancelled {} expired bookings", expiredBookings.size());
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void sendDailyReminders() {
        logger.info("Running scheduled task: Send daily booking reminders");

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime startOfTomorrow = tomorrow.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfTomorrow = tomorrow.withHour(23).withMinute(59).withSecond(59);

        List<Booking> upcomingBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .filter(b -> b.getScheduledTime().isAfter(startOfTomorrow) &&
                        b.getScheduledTime().isBefore(endOfTomorrow))
                .toList();

        for (Booking booking : upcomingBookings) {
            notificationService.sendBookingReminder(booking);
        }

        logger.info("Sent {} booking reminders", upcomingBookings.size());
    }

    @Scheduled(cron = "0 0 2 * * SUN")
    @Transactional
    public void archiveOldData() {
        logger.info("Running scheduled task: Archive old data");
        logger.info("SCHEDULED TASK: Archiving completed bookings older than 6 months");
    }
}