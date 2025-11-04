package com.hashedin.huspark.service;

import com.hashedin.huspark.constants.AppConstants;
import com.hashedin.huspark.dto.AuthResponse;
import com.hashedin.huspark.dto.LoginRequest;
import com.hashedin.huspark.dto.RegistrationRequest;
import com.hashedin.huspark.dto.ServiceProviderRegistrationRequest;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.ProviderStatus;
import com.hashedin.huspark.model.ServiceProvider;
import com.hashedin.huspark.model.User;
import com.hashedin.huspark.model.UserRole;
import com.hashedin.huspark.repository.ServiceProviderRepository;
import com.hashedin.huspark.repository.UserRepository;
import com.hashedin.huspark.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AuditService auditService;

    @Transactional
    public AuthResponse registerUser(RegistrationRequest request) {
        logger.info("Registering new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            logger.error("Email already exists: {}", request.getEmail());
            throw new BadRequestException("Email already registered");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setRole(request.getRole());

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully: {}", savedUser.getEmail());

        auditService.logAction(AppConstants.AUDIT_USER_REGISTRATION, savedUser.getId(), null,
                "User registered with role: " + savedUser.getRole());

        String token = jwtUtil.generateToken(savedUser.getEmail(), savedUser.getRole().name());

        return new AuthResponse(token, savedUser.getId(), savedUser.getEmail(),
                savedUser.getName(), savedUser.getRole());
    }

    @Transactional
    public AuthResponse registerServiceProvider(RegistrationRequest userRequest,
                                                ServiceProviderRegistrationRequest providerRequest) {
        logger.info("Registering new service provider with email: {}", userRequest.getEmail());

        userRequest.setRole(UserRole.SERVICE_PROVIDER);
        AuthResponse authResponse = registerUser(userRequest);

        User user = userRepository.findById(authResponse.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", authResponse.getUserId()));

        ServiceProvider provider = new ServiceProvider();
        provider.setUser(user);
        provider.setCompanyName(providerRequest.getCompanyName());
        provider.setDescription(providerRequest.getDescription());
        provider.setCertifications(providerRequest.getCertifications());
        provider.setServiceAreas(providerRequest.getServiceAreas());
        provider.setProviderStatus(ProviderStatus.PENDING);

        serviceProviderRepository.save(provider);
        logger.info("Service provider profile created for user: {}", user.getEmail());

        auditService.logAction(AppConstants.AUDIT_PROVIDER_REGISTRATION, user.getId(),
                provider.getId(), "Service provider registered and pending approval");

        return authResponse;
    }

    public AuthResponse login(LoginRequest request) {
        logger.info("User login attempt: {}", request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    logger.error("User not found: {}", request.getEmail());
                    return new ResourceNotFoundException("User", "email", request.getEmail());
                });

        logger.info("User logged in successfully: {}", user.getEmail());

        auditService.logAction(AppConstants.AUDIT_USER_LOGIN, user.getId(), null,
                "User logged in");

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponse(token, user.getId(), user.getEmail(),
                user.getName(), user.getRole());
    }
}