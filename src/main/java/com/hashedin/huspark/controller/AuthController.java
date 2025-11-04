package com.hashedin.huspark.controller;

import com.hashedin.huspark.dto.*;
import com.hashedin.huspark.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> registerUser(
            @Valid @RequestBody RegistrationRequest request) {
        logger.info("Registration request received for email: {}", request.getEmail());

        AuthResponse response = authService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "User registered successfully", response));
    }

    @PostMapping("/register/provider")
    public ResponseEntity<ApiResponse<AuthResponse>> registerServiceProvider(
            @Valid @RequestBody ServiceProviderFullRegistrationRequest request) {
        logger.info("Service provider registration request received for email: {}",
                request.getEmail());

        RegistrationRequest userRequest = new RegistrationRequest(
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                request.getPhone(),
                request.getAddress(),
                null
        );

        ServiceProviderRegistrationRequest providerRequest = new ServiceProviderRegistrationRequest(
                request.getCompanyName(),
                request.getDescription(),
                request.getCertifications(),
                request.getServiceAreas()
        );

        AuthResponse response = authService.registerServiceProvider(userRequest, providerRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true,
                        "Service provider registered successfully. Awaiting admin approval", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        logger.info("Login request received for email: {}", request.getEmail());

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(new ApiResponse<>(true, "Login successful", response));
    }
}