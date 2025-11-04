package com.hashedin.huspark.service;

import com.hashedin.huspark.dto.ReviewRequest;
import com.hashedin.huspark.dto.ReviewResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.*;
import com.hashedin.huspark.repository.BookingRepository;
import com.hashedin.huspark.repository.ReviewRepository;
import com.hashedin.huspark.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private static final Logger logger = LoggerFactory.getLogger(ReviewService.class);

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditService auditService;

    @Transactional
    public ReviewResponse createReview(ReviewRequest request) {
        logger.info("Creating review for booking: {}", request.getBookingId());

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        if (customer.getRole() != UserRole.CUSTOMER) {
            throw new BadRequestException("Only customers can submit reviews");
        }

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));

        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw new BadRequestException("You can only review your own bookings");
        }

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("You can only review completed bookings");
        }

        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw new BadRequestException("Review already exists for this booking");
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setCustomer(customer);
        review.setServiceProvider(booking.getServiceOffering().getServiceProvider());
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Review savedReview = reviewRepository.save(review);
        logger.info("Review created successfully for booking: {}", booking.getId());

        auditService.logAction("REVIEW_SUBMITTED", customer.getId(),
                booking.getServiceOffering().getServiceProvider().getId(),
                "Review submitted with rating: " + request.getRating());

        return mapToResponse(savedReview);
    }

    public ReviewResponse getReviewById(Long reviewId) {
        logger.info("Fetching review: {}", reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        return mapToResponse(review);
    }

    public ReviewResponse getReviewByBookingId(Long bookingId) {
        logger.info("Fetching review for booking: {}", bookingId);

        Review review = reviewRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "bookingId", bookingId));

        return mapToResponse(review);
    }

    public Page<ReviewResponse> getReviewsByProvider(Long providerId, Pageable pageable) {
        logger.info("Fetching reviews for provider: {}", providerId);
        return reviewRepository.findByServiceProviderId(providerId, pageable)
                .map(this::mapToResponse);
    }

    public Page<ReviewResponse> getMyReviews(Pageable pageable) {
        logger.info("Fetching current customer's reviews");

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        return reviewRepository.findByCustomerId(customer.getId(), pageable)
                .map(this::mapToResponse);
    }

    private ReviewResponse mapToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setBookingId(review.getBooking().getId());
        response.setCustomerId(review.getCustomer().getId());
        response.setCustomerName(review.getCustomer().getName());
        response.setServiceProviderId(review.getServiceProvider().getId());
        response.setProviderName(review.getServiceProvider().getUser().getName());
        response.setCompanyName(review.getServiceProvider().getCompanyName());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());
        return response;
    }
}