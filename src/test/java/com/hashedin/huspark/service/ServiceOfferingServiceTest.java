package com.hashedin.huspark.service;

import com.hashedin.huspark.dto.ServiceOfferingRequest;
import com.hashedin.huspark.dto.ServiceOfferingResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.*;
import com.hashedin.huspark.repository.*;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceOfferingServiceTest {

    @Mock
    private ServiceOfferingRepository serviceOfferingRepository;

    @Mock
    private ServiceProviderRepository serviceProviderRepository;

    @Mock
    private ServiceCategoryRepository serviceCategoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private ServiceOfferingService serviceOfferingService;

    private User providerUser;
    private ServiceProvider provider;
    private ServiceCategory category;
    private ServiceOffering offering;
    private ServiceOfferingRequest request;

    @BeforeEach
    void setUp() {
        providerUser = new User();
        providerUser.setId(1L);
        providerUser.setName("Provider User");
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
        offering.setDescription("Fix leaking pipes");
        offering.setPrice(new BigDecimal("100.00"));
        offering.setDurationMinutes(60);
        offering.setAvailable(true);
        offering.setStatus(ServiceStatus.PENDING);

        request = new ServiceOfferingRequest();
        request.setServiceCategoryId(1L);
        request.setServiceName("Pipe Repair");
        request.setDescription("Fix leaking pipes");
        request.setPrice(new BigDecimal("100.00"));
        request.setDurationMinutes(60);
        request.setAvailable(true);
    }

    @Test
    void testCreateServiceOffering_Success() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("provider@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(providerUser));
        when(serviceProviderRepository.findByUserId(any())).thenReturn(Optional.of(provider));
        when(serviceCategoryRepository.findById(any())).thenReturn(Optional.of(category));
        when(serviceOfferingRepository.save(any(ServiceOffering.class))).thenReturn(offering);
        when(reviewRepository.getAverageRatingByProviderId(any())).thenReturn(null);
        when(reviewRepository.countReviewsByProviderId(any())).thenReturn(0L);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());

        ServiceOfferingResponse response = serviceOfferingService.createServiceOffering(request);

        assertNotNull(response);
        assertEquals("Pipe Repair", response.getServiceName());
        assertEquals(ServiceStatus.PENDING, response.getStatus());
        verify(serviceOfferingRepository).save(any(ServiceOffering.class));
    }

    @Test
    void testCreateServiceOffering_ProviderNotApproved() {
        provider.setProviderStatus(ProviderStatus.PENDING);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("provider@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(providerUser));
        when(serviceProviderRepository.findByUserId(any())).thenReturn(Optional.of(provider));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            serviceOfferingService.createServiceOffering(request);
        });

        assertEquals("Service provider must be approved before creating services", exception.getMessage());
    }

    @Test
    void testUpdateServiceOffering_Success() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("provider@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(providerUser));
        when(serviceProviderRepository.findByUserId(any())).thenReturn(Optional.of(provider));
        when(serviceOfferingRepository.findById(any())).thenReturn(Optional.of(offering));
        when(serviceCategoryRepository.findById(any())).thenReturn(Optional.of(category));
        when(serviceOfferingRepository.save(any(ServiceOffering.class))).thenReturn(offering);
        when(reviewRepository.getAverageRatingByProviderId(any())).thenReturn(4.5);
        when(reviewRepository.countReviewsByProviderId(any())).thenReturn(10L);

        ServiceOfferingResponse response = serviceOfferingService.updateServiceOffering(1L, request);

        assertNotNull(response);
        verify(serviceOfferingRepository).save(any(ServiceOffering.class));
    }

    @Test
    void testApproveServiceOffering_Success() {
        when(serviceOfferingRepository.findById(any())).thenReturn(Optional.of(offering));
        when(serviceOfferingRepository.save(any(ServiceOffering.class))).thenReturn(offering);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());

        serviceOfferingService.approveServiceOffering(1L);

        verify(serviceOfferingRepository).save(any(ServiceOffering.class));
    }

    @Test
    void testRejectServiceOffering_Success() {
        when(serviceOfferingRepository.findById(any())).thenReturn(Optional.of(offering));
        when(serviceOfferingRepository.save(any(ServiceOffering.class))).thenReturn(offering);
        doNothing().when(auditService).logAction(anyString(), any(), any(), anyString());

        serviceOfferingService.rejectServiceOffering(1L);

        verify(serviceOfferingRepository).save(any(ServiceOffering.class));
    }

    @Test
    void testGetServiceOfferingById_Success() {
        when(serviceOfferingRepository.findById(any())).thenReturn(Optional.of(offering));
        when(reviewRepository.getAverageRatingByProviderId(any())).thenReturn(4.5);
        when(reviewRepository.countReviewsByProviderId(any())).thenReturn(10L);

        ServiceOfferingResponse response = serviceOfferingService.getServiceOfferingById(1L);

        assertNotNull(response);
        assertEquals("Pipe Repair", response.getServiceName());
    }

    @Test
    void testGetServiceOfferingById_NotFound() {
        when(serviceOfferingRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            serviceOfferingService.getServiceOfferingById(1L);
        });
    }
}