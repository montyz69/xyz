package com.hashedin.huspark.service;

import com.hashedin.huspark.model.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    public void sendBookingConfirmation(Booking booking) {
        logger.info("NOTIFICATION: Booking confirmation sent to customer: {} for booking: {}",
                booking.getCustomer().getEmail(), booking.getId());
        logger.info("NOTIFICATION: Booking details - Service: {}, Scheduled: {}, Amount: {}",
                booking.getServiceOffering().getServiceName(),
                booking.getScheduledTime(),
                booking.getTotalAmount());
    }

    public void sendBookingStatusUpdate(Booking booking) {
        logger.info("NOTIFICATION: Booking status update sent to customer: {} - Status: {}",
                booking.getCustomer().getEmail(), booking.getStatus());
        logger.info("NOTIFICATION: Booking ID: {}, Service: {}",
                booking.getId(), booking.getServiceOffering().getServiceName());
    }

    public void sendBookingCancellation(Booking booking) {
        logger.info("NOTIFICATION: Booking cancellation notification sent to customer: {}",
                booking.getCustomer().getEmail());
        logger.info("NOTIFICATION: Cancelled booking ID: {}, Service: {}",
                booking.getId(), booking.getServiceOffering().getServiceName());
    }

    public void sendBookingReminder(Booking booking) {
        logger.info("NOTIFICATION: Booking reminder sent to customer: {} for booking: {}",
                booking.getCustomer().getEmail(), booking.getId());
        logger.info("NOTIFICATION: Reminder - Service: {}, Scheduled: {}",
                booking.getServiceOffering().getServiceName(),
                booking.getScheduledTime());
    }

    public void sendPaymentConfirmation(Booking booking, String transactionId) {
        logger.info("NOTIFICATION: Payment confirmation sent to customer: {}",
                booking.getCustomer().getEmail());
        logger.info("NOTIFICATION: Payment successful - Transaction ID: {}, Amount: {}",
                transactionId, booking.getTotalAmount());
    }

    public void sendProviderApproval(Long providerId, String email, String companyName) {
        logger.info("NOTIFICATION: Provider approval notification sent to: {}", email);
        logger.info("NOTIFICATION: Company: {} has been approved as a service provider", companyName);
    }

    public void sendProviderRejection(Long providerId, String email, String companyName) {
        logger.info("NOTIFICATION: Provider rejection notification sent to: {}", email);
        logger.info("NOTIFICATION: Company: {} application has been rejected", companyName);
    }

    public void sendServiceApproval(String providerEmail, String serviceName) {
        logger.info("NOTIFICATION: Service approval notification sent to: {}", providerEmail);
        logger.info("NOTIFICATION: Service: {} has been approved", serviceName);
    }

    public void sendServiceRejection(String providerEmail, String serviceName) {
        logger.info("NOTIFICATION: Service rejection notification sent to: {}", providerEmail);
        logger.info("NOTIFICATION: Service: {} has been rejected", serviceName);
    }
}