package com.hashedin.huspark.service;

import com.hashedin.huspark.dto.BookingRequest;
import com.hashedin.huspark.dto.BookingResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.*;
import com.hashedin.huspark.repository.BookingRepository;
import com.hashedin.huspark.repository.ServiceOfferingRepository;
import com.hashedin.huspark.repository.ServiceProviderRepository;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ServiceOfferingRepository serviceOfferingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ServiceProviderRepository serviceProviderRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private BookingService bookingService;

    private User customer;
    private User providerUser;
    private ServiceProvider provider;
    private ServiceCategory category;
    private ServiceOffering offering;
    private Booking booking;
    private BookingRequest bookingRequest;

    @BeforeEach
    void setUp() {
        customer = new User();
        customer.setId(1L);
        customer.setName("John Customer");
        customer.setEmail("customer@example.com");
        customer.setRole(UserRole.CUSTOMER);

        providerUser = new User();
        providerUser.setId(2L);
        providerUser.setName("Jane Provider");
        providerUser.setEmail("provider@example.com");
        providerUser.setRole(UserRole.SERVICE_PROVIDER);

        provider = new ServiceProvider();
        provider.setId(1L);
        provider.setUser(providerUser);
        provider.setCompanyName("Test Company");
        provider.setProviderStatus(ProviderStatus.APPROVED);

        category = new ServiceCategory();
        category.setId(1L);
        category.setName("Plumbing");

        offering = new ServiceOffering();
        offering.setId(1L);
        offering.setServiceProvider(provider);
        offering.setServiceCategory(category);
        offering.setServiceName("Pipe Repair");
        offering.setPrice(new BigDecimal("100.00"));
        offering.setStatus(ServiceStatus.APPROVED);
        offering.setAvailable(true);

        booking = new Booking();
        booking.setId(1L);
        booking.setCustomer(customer);
        booking.setServiceOffering(offering);
        booking.setScheduledTime(LocalDateTime.now().plusDays(1));
        booking.setServiceAddress("123 Main St");
        booking.setStatus(BookingStatus.PENDING);
        booking.setTotalAmount(new BigDecimal("100.00"));

        bookingRequest = new BookingRequest();
        bookingRequest.setServiceOfferingId(1L);
        bookingRequest.setScheduledTime(LocalDateTime.now().plusDays(1));
        bookingRequest.setServiceAddress("123 Main St");
        bookingRequest.setNotes("Please call before arriving");
    }

    @Test
    void testCreateBooking_Success() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(serviceOfferingRepository.findById(any())).thenReturn(Optional.of(offering));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());
        doNothing().when(notificationService).sendBookingConfirmation(any(Booking.class));

        BookingResponse response = bookingService.createBooking(bookingRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Pipe Repair", response.getServiceName());
        assertEquals(BookingStatus.PENDING, response.getStatus());
        verify(bookingRepository).save(any(Booking.class));
        verify(notificationService).sendBookingConfirmation(any(Booking.class));
    }

    @Test
    void testCreateBooking_NotCustomer() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("provider@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(providerUser));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            bookingService.createBooking(bookingRequest);
        });

        assertEquals("Only customers can create bookings", exception.getMessage());
    }

    @Test
    void testCreateBooking_ServiceNotApproved() {
        offering.setStatus(ServiceStatus.PENDING);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(serviceOfferingRepository.findById(any())).thenReturn(Optional.of(offering));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            bookingService.createBooking(bookingRequest);
        });

        assertEquals("Service is not approved for booking", exception.getMessage());
    }

    @Test
    void testCreateBooking_ServiceNotAvailable() {
        offering.setAvailable(false);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(serviceOfferingRepository.findById(any())).thenReturn(Optional.of(offering));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            bookingService.createBooking(bookingRequest);
        });

        assertEquals("Service is currently unavailable", exception.getMessage());
    }

    @Test
    void testCancelBooking_Success() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());
        doNothing().when(notificationService).sendBookingCancellation(any(Booking.class));

        bookingService.cancelBooking(1L);

        verify(bookingRepository).save(any(Booking.class));
        verify(notificationService).sendBookingCancellation(any(Booking.class));
    }

    @Test
    void testCancelBooking_CannotCancelCompleted() {
        booking.setStatus(BookingStatus.COMPLETED);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            bookingService.cancelBooking(1L);
        });

        assertEquals("Cannot cancel a completed booking", exception.getMessage());
    }

    @Test
    void testUpdateBookingStatus_Success() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());
        doNothing().when(notificationService).sendBookingStatusUpdate(any(Booking.class));

        BookingResponse response = bookingService.updateBookingStatus(1L, BookingStatus.CONFIRMED);

        assertNotNull(response);
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void testGetBookingById_Success() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));

        BookingResponse response = bookingService.getBookingById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Pipe Repair", response.getServiceName());
    }

    @Test
    void testGetBookingById_NotFound() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            bookingService.getBookingById(1L);
        });
    }
}