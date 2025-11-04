package com.hashedin.huspark.service;

import com.hashedin.huspark.dto.BookingRequest;
import com.hashedin.huspark.dto.BookingResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.*;
import com.hashedin.huspark.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ServiceOfferingRepository serviceOfferingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        logger.info("Creating booking for service offering: {}", request.getServiceOfferingId());

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        if (customer.getRole() != UserRole.CUSTOMER) {
            throw new BadRequestException("Only customers can create bookings");
        }

        ServiceOffering offering = serviceOfferingRepository.findById(request.getServiceOfferingId())
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOffering", "id",
                        request.getServiceOfferingId()));

        if (offering.getStatus() != ServiceStatus.APPROVED) {
            throw new BadRequestException("Service is not approved for booking");
        }

        if (!offering.getAvailable()) {
            throw new BadRequestException("Service is currently unavailable");
        }

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setServiceOffering(offering);
        booking.setScheduledTime(request.getScheduledTime());
        booking.setServiceAddress(request.getServiceAddress());
        booking.setNotes(request.getNotes());
        booking.setStatus(BookingStatus.PENDING);
        booking.setTotalAmount(offering.getPrice());
        booking.setPaymentStatus(PaymentStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);
        logger.info("Booking created successfully: {}", savedBooking.getId());

        auditService.logAction("BOOKING_CREATED", customer.getId(),
                offering.getServiceProvider().getId(),
                "Booking created for: " + offering.getServiceName());

        notificationService.sendBookingConfirmation(savedBooking);

        return mapToResponse(savedBooking);
    }

    @Transactional
    public BookingResponse updateBookingStatus(Long bookingId, BookingStatus status) {
        logger.info("Updating booking status: {} to {}", bookingId, status);

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        boolean isCustomer = booking.getCustomer().getId().equals(user.getId());
        boolean isProvider = false;

        if (user.getRole() == UserRole.SERVICE_PROVIDER) {
            ServiceProvider provider = serviceProviderRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new BadRequestException("Service provider profile not found"));
            isProvider = booking.getServiceOffering().getServiceProvider().getId().equals(provider.getId());
        }

        if (!isCustomer && !isProvider && user.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("You don't have permission to update this booking");
        }

        if (status == BookingStatus.CANCELLED) {
            if (booking.getStatus() == BookingStatus.COMPLETED) {
                throw new BadRequestException("Cannot cancel a completed booking");
            }
        }

        booking.setStatus(status);
        Booking updatedBooking = bookingRepository.save(booking);

        logger.info("Booking status updated successfully: {}", updatedBooking.getId());
        auditService.logAction("BOOKING_STATUS_UPDATED", user.getId(),
                booking.getServiceOffering().getServiceProvider().getId(),
                "Booking status updated to: " + status);

        notificationService.sendBookingStatusUpdate(updatedBooking);

        return mapToResponse(updatedBooking);
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        logger.info("Cancelling booking: {}", bookingId);

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        if (!booking.getCustomer().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("You can only cancel your own bookings");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel a completed booking");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        logger.info("Booking cancelled successfully: {}", bookingId);
        auditService.logAction("BOOKING_CANCELLED", user.getId(),
                booking.getServiceOffering().getServiceProvider().getId(),
                "Booking cancelled");

        notificationService.sendBookingCancellation(booking);
    }

    public BookingResponse getBookingById(Long bookingId) {
        logger.info("Fetching booking: {}", bookingId);

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        boolean isCustomer = booking.getCustomer().getId().equals(user.getId());
        boolean isProvider = false;

        if (user.getRole() == UserRole.SERVICE_PROVIDER) {
            ServiceProvider provider = serviceProviderRepository.findByUserId(user.getId()).orElse(null);
            if (provider != null) {
                isProvider = booking.getServiceOffering().getServiceProvider().getId().equals(provider.getId());
            }
        }

        if (!isCustomer && !isProvider && user.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("You don't have permission to view this booking");
        }

        return mapToResponse(booking);
    }

    public Page<BookingResponse> getMyBookings(Pageable pageable) {
        logger.info("Fetching current user's bookings");

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        if (user.getRole() == UserRole.CUSTOMER) {
            return bookingRepository.findByCustomerId(user.getId(), pageable)
                    .map(this::mapToResponse);
        } else if (user.getRole() == UserRole.SERVICE_PROVIDER) {
            ServiceProvider provider = serviceProviderRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new BadRequestException("Service provider profile not found"));
            return bookingRepository.findByServiceOfferingServiceProviderId(provider.getId(), pageable)
                    .map(this::mapToResponse);
        } else {
            throw new BadRequestException("Invalid user role for fetching bookings");
        }
    }

    public Page<BookingResponse> getAllBookings(Pageable pageable) {
        logger.info("Fetching all bookings");
        return bookingRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<BookingResponse> getBookingsByStatus(BookingStatus status, Pageable pageable) {
        logger.info("Fetching bookings by status: {}", status);
        return bookingRepository.findByStatus(status, pageable).map(this::mapToResponse);
    }

    private BookingResponse mapToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setCustomerId(booking.getCustomer().getId());
        response.setCustomerName(booking.getCustomer().getName());
        response.setServiceOfferingId(booking.getServiceOffering().getId());
        response.setServiceName(booking.getServiceOffering().getServiceName());
        response.setProviderName(booking.getServiceOffering().getServiceProvider().getUser().getName());
        response.setCompanyName(booking.getServiceOffering().getServiceProvider().getCompanyName());
        response.setScheduledTime(booking.getScheduledTime());
        response.setServiceAddress(booking.getServiceAddress());
        response.setStatus(booking.getStatus());
        response.setTotalAmount(booking.getTotalAmount());
        response.setPaymentStatus(booking.getPaymentStatus());
        response.setNotes(booking.getNotes());
        response.setCreatedAt(booking.getCreatedAt());
        return response;
    }
}