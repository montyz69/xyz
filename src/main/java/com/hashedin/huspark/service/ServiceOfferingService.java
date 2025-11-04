package com.hashedin.huspark.service;

import com.hashedin.huspark.constants.AppConstants;
import com.hashedin.huspark.dto.ServiceOfferingRequest;
import com.hashedin.huspark.dto.ServiceOfferingResponse;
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

@Service
public class ServiceOfferingService {

    private static final Logger logger = LoggerFactory.getLogger(ServiceOfferingService.class);

    @Autowired
    private ServiceOfferingRepository serviceOfferingRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private AuditService auditService;

    @Transactional
    public ServiceOfferingResponse createServiceOffering(ServiceOfferingRequest request) {
        logger.info("Creating service offering: {}", request.getServiceName());

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        ServiceProvider provider = serviceProviderRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Service provider profile not found"));

        if (provider.getProviderStatus() != ProviderStatus.APPROVED) {
            throw new BadRequestException("Service provider must be approved before creating services");
        }

        ServiceCategory category = serviceCategoryRepository.findById(request.getServiceCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("ServiceCategory", "id",
                        request.getServiceCategoryId()));

        ServiceOffering offering = new ServiceOffering();
        offering.setServiceProvider(provider);
        offering.setServiceCategory(category);
        offering.setServiceName(request.getServiceName());
        offering.setDescription(request.getDescription());
        offering.setPrice(request.getPrice());
        offering.setDurationMinutes(request.getDurationMinutes());
        offering.setAvailable(request.getAvailable() != null ? request.getAvailable() : true);
        offering.setStatus(ServiceStatus.PENDING);

        ServiceOffering savedOffering = serviceOfferingRepository.save(offering);
        logger.info("Service offering created successfully: {}", savedOffering.getServiceName());

        auditService.logAction("SERVICE_CREATED", user.getId(), provider.getId(),
                "Service offering created: " + savedOffering.getServiceName());

        return mapToResponse(savedOffering);
    }

    @Transactional
    public ServiceOfferingResponse updateServiceOffering(Long id, ServiceOfferingRequest request) {
        logger.info("Updating service offering: {}", id);

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        ServiceProvider provider = serviceProviderRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Service provider profile not found"));

        ServiceOffering offering = serviceOfferingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOffering", "id", id));

        if (!offering.getServiceProvider().getId().equals(provider.getId())) {
            throw new BadRequestException("You can only update your own service offerings");
        }

        ServiceCategory category = serviceCategoryRepository.findById(request.getServiceCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("ServiceCategory", "id",
                        request.getServiceCategoryId()));

        offering.setServiceCategory(category);
        offering.setServiceName(request.getServiceName());
        offering.setDescription(request.getDescription());
        offering.setPrice(request.getPrice());
        offering.setDurationMinutes(request.getDurationMinutes());
        if (request.getAvailable() != null) {
            offering.setAvailable(request.getAvailable());
        }

        ServiceOffering updatedOffering = serviceOfferingRepository.save(offering);
        logger.info("Service offering updated successfully: {}", updatedOffering.getServiceName());

        return mapToResponse(updatedOffering);
    }

    @Transactional
    public void approveServiceOffering(Long id) {
        logger.info("Approving service offering: {}", id);

        ServiceOffering offering = serviceOfferingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOffering", "id", id));

        offering.setStatus(ServiceStatus.APPROVED);
        serviceOfferingRepository.save(offering);

        logger.info("Service offering approved: {}", id);
        auditService.logAction("SERVICE_APPROVED", null, offering.getServiceProvider().getId(),
                "Service offering approved: " + offering.getServiceName());
    }

    @Transactional
    public void rejectServiceOffering(Long id) {
        logger.info("Rejecting service offering: {}", id);

        ServiceOffering offering = serviceOfferingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOffering", "id", id));

        offering.setStatus(ServiceStatus.REJECTED);
        serviceOfferingRepository.save(offering);

        logger.info("Service offering rejected: {}", id);
        auditService.logAction("SERVICE_REJECTED", null, offering.getServiceProvider().getId(),
                "Service offering rejected: " + offering.getServiceName());
    }

    public ServiceOfferingResponse getServiceOfferingById(Long id) {
        logger.info("Fetching service offering: {}", id);

        ServiceOffering offering = serviceOfferingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOffering", "id", id));

        return mapToResponse(offering);
    }

    public Page<ServiceOfferingResponse> getAllServiceOfferings(Pageable pageable) {
        logger.info("Fetching all service offerings");
        return serviceOfferingRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<ServiceOfferingResponse> getServiceOfferingsByCategory(Long categoryId, Pageable pageable) {
        logger.info("Fetching service offerings by category: {}", categoryId);
        return serviceOfferingRepository.findAvailableServicesByCategoryId(categoryId, pageable)
                .map(this::mapToResponse);
    }

    public Page<ServiceOfferingResponse> getServiceOfferingsByProvider(Long providerId, Pageable pageable) {
        logger.info("Fetching service offerings by provider: {}", providerId);
        return serviceOfferingRepository.findByServiceProviderId(providerId, pageable)
                .map(this::mapToResponse);
    }

    public Page<ServiceOfferingResponse> getMyServiceOfferings(Pageable pageable) {
        logger.info("Fetching current provider's service offerings");

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        ServiceProvider provider = serviceProviderRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Service provider profile not found"));

        return serviceOfferingRepository.findByServiceProviderId(provider.getId(), pageable)
                .map(this::mapToResponse);
    }

    public Page<ServiceOfferingResponse> getPendingServiceOfferings(Pageable pageable) {
        logger.info("Fetching pending service offerings");
        return serviceOfferingRepository.findByStatus(ServiceStatus.PENDING, pageable)
                .map(this::mapToResponse);
    }

    private ServiceOfferingResponse mapToResponse(ServiceOffering offering) {
        ServiceOfferingResponse response = new ServiceOfferingResponse();
        response.setId(offering.getId());
        response.setServiceProviderId(offering.getServiceProvider().getId());
        response.setProviderName(offering.getServiceProvider().getUser().getName());
        response.setCompanyName(offering.getServiceProvider().getCompanyName());
        response.setServiceCategoryId(offering.getServiceCategory().getId());
        response.setCategoryName(offering.getServiceCategory().getName());
        response.setServiceName(offering.getServiceName());
        response.setDescription(offering.getDescription());
        response.setPrice(offering.getPrice());
        response.setDurationMinutes(offering.getDurationMinutes());
        response.setAvailable(offering.getAvailable());
        response.setStatus(offering.getStatus());
        response.setCreatedAt(offering.getCreatedAt());

        Double avgRating = reviewRepository.getAverageRatingByProviderId(
                offering.getServiceProvider().getId());
        Long totalReviews = reviewRepository.countReviewsByProviderId(
                offering.getServiceProvider().getId());
        response.setAverageRating(avgRating);
        response.setTotalReviews(totalReviews);

        return response;
    }
}