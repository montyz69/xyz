package com.hashedin.huspark.service;

import com.hashedin.huspark.constants.AppConstants;
import com.hashedin.huspark.dto.ServiceProviderResponse;
import com.hashedin.huspark.dto.UserResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.*;
import com.hashedin.huspark.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private NotificationService notificationService;

    public Page<UserResponse> getAllUsers(Pageable pageable) {
        logger.info("Admin fetching all users");
        return userRepository.findAll(pageable).map(this::mapUserToResponse);
    }

    public Page<UserResponse> getUsersByRole(UserRole role, Pageable pageable) {
        logger.info("Admin fetching users by role: {}", role);
        return userRepository.findByRole(role, pageable).map(this::mapUserToResponse);
    }

    @Transactional
    public UserResponse blockUser(Long userId) {
        logger.info("Admin blocking user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getRole() == UserRole.ADMIN) {
            throw new BadRequestException("Cannot block admin users");
        }

        user.setStatus(UserStatus.BLOCKED);
        User updatedUser = userRepository.save(user);

        logger.info("User blocked successfully: {}", userId);
        auditService.logAction(AppConstants.AUDIT_USER_BLOCKED, userId, null,
                "User blocked by admin");

        return mapUserToResponse(updatedUser);
    }

    @Transactional
    public UserResponse unblockUser(Long userId) {
        logger.info("Admin unblocking user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setStatus(UserStatus.ACTIVE);
        User updatedUser = userRepository.save(user);

        logger.info("User unblocked successfully: {}", userId);
        auditService.logAction(AppConstants.AUDIT_USER_UNBLOCKED, userId, null,
                "User unblocked by admin");

        return mapUserToResponse(updatedUser);
    }

    public Page<ServiceProviderResponse> getAllProviders(Pageable pageable) {
        logger.info("Admin fetching all service providers");
        return serviceProviderRepository.findAll(pageable).map(this::mapProviderToResponse);
    }

    public Page<ServiceProviderResponse> getPendingProviders(Pageable pageable) {
        logger.info("Admin fetching pending service providers");
        return serviceProviderRepository.findByProviderStatus(ProviderStatus.PENDING, pageable)
                .map(this::mapProviderToResponse);
    }

    @Transactional
    public ServiceProviderResponse approveProvider(Long providerId) {
        logger.info("Admin approving service provider: {}", providerId);

        ServiceProvider provider = serviceProviderRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceProvider", "id", providerId));

        provider.setProviderStatus(ProviderStatus.APPROVED);
        ServiceProvider updatedProvider = serviceProviderRepository.save(provider);

        logger.info("Service provider approved successfully: {}", providerId);
        auditService.logAction(AppConstants.AUDIT_PROVIDER_APPROVED,
                provider.getUser().getId(), providerId,
                "Service provider approved by admin");

        notificationService.sendProviderApproval(providerId,
                provider.getUser().getEmail(),
                provider.getCompanyName());

        return mapProviderToResponse(updatedProvider);
    }

    @Transactional
    public ServiceProviderResponse rejectProvider(Long providerId) {
        logger.info("Admin rejecting service provider: {}", providerId);

        ServiceProvider provider = serviceProviderRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceProvider", "id", providerId));

        provider.setProviderStatus(ProviderStatus.REJECTED);
        ServiceProvider updatedProvider = serviceProviderRepository.save(provider);

        logger.info("Service provider rejected: {}", providerId);
        auditService.logAction(AppConstants.AUDIT_PROVIDER_REJECTED,
                provider.getUser().getId(), providerId,
                "Service provider rejected by admin");

        notificationService.sendProviderRejection(providerId,
                provider.getUser().getEmail(),
                provider.getCompanyName());

        return mapProviderToResponse(updatedProvider);
    }

    public DashboardStats getDashboardStats() {
        logger.info("Admin fetching dashboard statistics");

        DashboardStats stats = new DashboardStats();
        stats.setTotalUsers(userRepository.count());
        stats.setTotalCustomers(userRepository.findByRole(UserRole.CUSTOMER, Pageable.unpaged()).getTotalElements());
        stats.setTotalProviders(serviceProviderRepository.count());
        stats.setTotalBookings(bookingRepository.count());
        stats.setCompletedBookings(bookingRepository.findByStatus(BookingStatus.COMPLETED, Pageable.unpaged()).getTotalElements());
        stats.setPendingBookings(bookingRepository.findByStatus(BookingStatus.PENDING, Pageable.unpaged()).getTotalElements());

        return stats;
    }

    private UserResponse mapUserToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    private ServiceProviderResponse mapProviderToResponse(ServiceProvider provider) {
        ServiceProviderResponse response = new ServiceProviderResponse();
        response.setId(provider.getId());
        response.setUserId(provider.getUser().getId());
        response.setUserName(provider.getUser().getName());
        response.setEmail(provider.getUser().getEmail());
        response.setPhone(provider.getUser().getPhone());
        response.setCompanyName(provider.getCompanyName());
        response.setDescription(provider.getDescription());
        response.setCertifications(provider.getCertifications());
        response.setServiceAreas(provider.getServiceAreas());
        response.setProviderStatus(provider.getProviderStatus());
        response.setCreatedAt(provider.getCreatedAt());

        Double avgRating = reviewRepository.getAverageRatingByProviderId(provider.getId());
        Long totalReviews = reviewRepository.countReviewsByProviderId(provider.getId());
        Long completedBookings = bookingRepository.countCompletedBookingsByProviderId(provider.getId());

        response.setAverageRating(avgRating);
        response.setTotalReviews(totalReviews);
        response.setCompletedBookings(completedBookings);

        return response;
    }

    public static class DashboardStats {
        private Long totalUsers;
        private Long totalCustomers;
        private Long totalProviders;
        private Long totalBookings;
        private Long completedBookings;
        private Long pendingBookings;

        public Long getTotalUsers() {
            return totalUsers;
        }

        public void setTotalUsers(Long totalUsers) {
            this.totalUsers = totalUsers;
        }

        public Long getTotalCustomers() {
            return totalCustomers;
        }

        public void setTotalCustomers(Long totalCustomers) {
            this.totalCustomers = totalCustomers;
        }

        public Long getTotalProviders() {
            return totalProviders;
        }

        public void setTotalProviders(Long totalProviders) {
            this.totalProviders = totalProviders;
        }

        public Long getTotalBookings() {
            return totalBookings;
        }

        public void setTotalBookings(Long totalBookings) {
            this.totalBookings = totalBookings;
        }

        public Long getCompletedBookings() {
            return completedBookings;
        }

        public void setCompletedBookings(Long completedBookings) {
            this.completedBookings = completedBookings;
        }

        public Long getPendingBookings() {
            return pendingBookings;
        }

        public void setPendingBookings(Long pendingBookings) {
            this.pendingBookings = pendingBookings;
        }
    }
}