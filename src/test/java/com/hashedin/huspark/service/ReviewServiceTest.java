package com.hashedin.huspark.service;

import com.hashedin.huspark.dto.ReviewRequest;
import com.hashedin.huspark.dto.ReviewResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.*;
import com.hashedin.huspark.repository.BookingRepository;
import com.hashedin.huspark.repository.ReviewRepository;
import com.hashedin.huspark.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private ReviewService reviewService;

    private User customer;
    private ServiceProvider provider;
    private Booking booking;
    private Review review;
    private ReviewRequest reviewRequest;

    @BeforeEach
    void setUp() {
        customer = new User();
        customer.setId(1L);
        customer.setName("John Customer");
        customer.setEmail("customer@example.com");
        customer.setRole(UserRole.CUSTOMER);

        User providerUser = new User();
        providerUser.setId(2L);
        providerUser.setName("Jane Provider");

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
        offering.setServiceName("Pipe Repair");

        booking = new Booking();
        booking.setId(1L);
        booking.setCustomer(customer);
        booking.setServiceOffering(offering);
        booking.setStatus(BookingStatus.COMPLETED);

        review = new Review();
        review.setId(1L);
        review.setBooking(booking);
        review.setCustomer(customer);
        review.setServiceProvider(provider);
        review.setRating(5);
        review.setComment("Excellent service!");

        reviewRequest = new ReviewRequest();
        reviewRequest.setBookingId(1L);
        reviewRequest.setRating(5);
        reviewRequest.setComment("Excellent service!");
    }

    @Test
    void testCreateReview_Success() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));
        when(reviewRepository.existsByBookingId(any())).thenReturn(false);
        when(reviewRepository.save(any(Review.class))).thenReturn(review);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());

        ReviewResponse response = reviewService.createReview(reviewRequest);

        assertNotNull(response);
        assertEquals(5, response.getRating());
        assertEquals("Excellent service!", response.getComment());
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void testCreateReview_NotCustomer() {
        User providerUser = new User();
        providerUser.setId(2L);
        providerUser.setEmail("provider@example.com");
        providerUser.setRole(UserRole.SERVICE_PROVIDER);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("provider@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(providerUser));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            reviewService.createReview(reviewRequest);
        });

        assertEquals("Only customers can submit reviews", exception.getMessage());
    }

    @Test
    void testCreateReview_NotCustomerBooking() {
        User anotherCustomer = new User();
        anotherCustomer.setId(2L);
        anotherCustomer.setEmail("another@example.com");
        anotherCustomer.setRole(UserRole.CUSTOMER);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("another@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(anotherCustomer));
        when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            reviewService.createReview(reviewRequest);
        });

        assertEquals("You can only review your own bookings", exception.getMessage());
    }

    @Test
    void testCreateReview_BookingNotCompleted() {
        booking.setStatus(BookingStatus.PENDING);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            reviewService.createReview(reviewRequest);
        });

        assertEquals("You can only review completed bookings", exception.getMessage());
    }

    @Test
    void testCreateReview_AlreadyExists() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));
        when(reviewRepository.existsByBookingId(any())).thenReturn(true);

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            reviewService.createReview(reviewRequest);
        });

        assertEquals("Review already exists for this booking", exception.getMessage());
    }

    @Test
    void testGetReviewById_Success() {
        when(reviewRepository.findById(any())).thenReturn(Optional.of(review));

        ReviewResponse response = reviewService.getReviewById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(5, response.getRating());
        assertEquals("Excellent service!", response.getComment());
    }

    @Test
    void testGetReviewById_NotFound() {
        when(reviewRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            reviewService.getReviewById(1L);
        });
    }

    @Test
    void testGetReviewByBookingId_Success() {
        when(reviewRepository.findByBookingId(any())).thenReturn(Optional.of(review));

        ReviewResponse response = reviewService.getReviewByBookingId(1L);

        assertNotNull(response);
        assertEquals(1L, response.getBookingId());
    }

    @Test
    void testGetReviewByBookingId_NotFound() {
        when(reviewRepository.findByBookingId(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            reviewService.getReviewByBookingId(1L);
        });
    }
}