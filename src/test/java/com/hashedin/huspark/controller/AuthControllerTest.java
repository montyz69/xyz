package com.hashedin.huspark.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hashedin.huspark.dto.*;
import com.hashedin.huspark.model.UserRole;
import com.hashedin.huspark.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private AuthResponse authResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();

        authResponse = new AuthResponse();
        authResponse.setToken("jwt-token");
        authResponse.setUserId(1L);
        authResponse.setEmail("test@example.com");
        authResponse.setName("Test User");
        authResponse.setRole(UserRole.CUSTOMER);
    }

    @Test
    void testRegisterUser_Success() throws Exception {
        RegistrationRequest request = new RegistrationRequest();
        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setPhone("1234567890");
        request.setAddress("123 Main St");
        request.setRole(UserRole.CUSTOMER);

        when(authService.registerUser(any(RegistrationRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("jwt-token"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"));
    }

    @Test
    void testRegisterServiceProvider_Success() throws Exception {
        ServiceProviderFullRegistrationRequest request = new ServiceProviderFullRegistrationRequest();
        request.setName("Provider User");
        request.setEmail("provider@example.com");
        request.setPassword("password123");
        request.setPhone("1234567890");
        request.setAddress("123 Main St");
        request.setCompanyName("Test Company");
        request.setDescription("Test Description");
        request.setCertifications("Test Certs");
        request.setServiceAreas("Area 1, Area 2");

        authResponse.setRole(UserRole.SERVICE_PROVIDER);
        when(authService.registerServiceProvider(any(RegistrationRequest.class),
                any(ServiceProviderRegistrationRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/register/provider")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("jwt-token"));
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");

        when(authService.login(any(LoginRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("jwt-token"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"));
    }
}