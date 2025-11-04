package com.hashedin.huspark.service;

import com.hashedin.huspark.dto.PaymentRequest;
import com.hashedin.huspark.dto.PaymentResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.*;
import com.hashedin.huspark.repository.BookingRepository;
import com.hashedin.huspark.repository.PaymentRepository;
import com.hashedin.huspark.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing payment for booking: {}", request.getBookingId());

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));

        if (!booking.getCustomer().getId().equals(user.getId())) {
            throw new BadRequestException("You can only pay for your own bookings");
        }

        if (booking.getPaymentStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Payment already completed for this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Cannot process payment for cancelled booking");
        }

        if (paymentRepository.findByBookingId(booking.getId()).isPresent()) {
            throw new BadRequestException("Payment record already exists for this booking");
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PROCESSING);
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString());

        Payment savedPayment = paymentRepository.save(payment);

        boolean paymentSuccess = simulatePaymentGateway();

        if (paymentSuccess) {
            savedPayment.setStatus(PaymentStatus.COMPLETED);
            savedPayment.setPaymentDate(LocalDateTime.now());
            booking.setPaymentStatus(PaymentStatus.COMPLETED);

            logger.info("Payment successful for booking: {}", booking.getId());
        } else {
            savedPayment.setStatus(PaymentStatus.FAILED);
            booking.setPaymentStatus(PaymentStatus.FAILED);

            logger.error("Payment failed for booking: {}", booking.getId());
        }

        paymentRepository.save(savedPayment);
        bookingRepository.save(booking);

        auditService.logAction("PAYMENT_PROCESSED", user.getId(),
                booking.getServiceOffering().getServiceProvider().getId(),
                "Payment processed with status: " + savedPayment.getStatus());

        if (paymentSuccess) {
            notificationService.sendPaymentConfirmation(booking, savedPayment.getTransactionId());
        }

        return mapToResponse(savedPayment);
    }

    private boolean simulatePaymentGateway() {
        logger.info("SIMULATED PAYMENT GATEWAY: Processing payment...");
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        logger.info("SIMULATED PAYMENT GATEWAY: Payment successful");
        return true;
    }

    public PaymentResponse getPaymentByBookingId(Long bookingId) {
        logger.info("Fetching payment for booking: {}", bookingId);

        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "bookingId", bookingId));

        return mapToResponse(payment);
    }

    public PaymentResponse getPaymentById(Long paymentId) {
        logger.info("Fetching payment: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        return mapToResponse(payment);
    }

    public Page<PaymentResponse> getAllPayments(Pageable pageable) {
        logger.info("Fetching all payments");
        return paymentRepository.findAll(pageable).map(this::mapToResponse);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setBookingId(payment.getBooking().getId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setTransactionId(payment.getTransactionId());
        response.setPaymentDate(payment.getPaymentDate());
        response.setCreatedAt(payment.getCreatedAt());
        return response;
    }
}