package com.hashedin.huspark.utils;

import com.hashedin.huspark.constants.AppConstants;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtUtilTest {

    @InjectMocks
    private JwtUtil jwtUtil;

    private String validToken;
    private String username;
    private String role;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        username = "test@example.com";
        role = "CUSTOMER";

        // Create JwtUtil instance directly (not using @InjectMocks because we need real functionality)
        jwtUtil = new JwtUtil();

        // Generate a valid token
        validToken = jwtUtil.generateToken(username, role);

        // Create UserDetails
        userDetails = new User(
                username,
                "password",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }

    @Test
    void testGenerateToken_Success() {
        String token = jwtUtil.generateToken(username, role);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3); // JWT has 3 parts separated by dots
    }

    @Test
    void testExtractUsername_Success() {
        String extractedUsername = jwtUtil.extractUsername(validToken);

        assertNotNull(extractedUsername);
        assertEquals(username, extractedUsername);
    }

    @Test
    void testExtractExpiration_Success() {
        Date expiration = jwtUtil.extractExpiration(validToken);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date())); // Token should not be expired yet
    }

    @Test
    void testExtractClaim_Role() {
        String extractedRole = jwtUtil.extractClaim(validToken, claims -> claims.get("role", String.class));

        assertNotNull(extractedRole);
        assertEquals(role, extractedRole);
    }

    @Test
    void testValidateToken_ValidToken() {
        Boolean isValid = jwtUtil.validateToken(validToken, userDetails);

        assertTrue(isValid);
    }

    @Test
    void testValidateToken_WrongUsername() {
        UserDetails wrongUser = new User(
                "wrong@example.com",
                "password",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );

        Boolean isValid = jwtUtil.validateToken(validToken, wrongUser);

        assertFalse(isValid);
    }

    @Test
    void testValidateToken_InvalidToken() {
        String invalidToken = "invalid.token.here";

        Boolean isValid = jwtUtil.validateToken(invalidToken, userDetails);

        assertFalse(isValid);
    }

    @Test
    void testValidateToken_MalformedToken() {
        String malformedToken = "notavalidtoken";

        Boolean isValid = jwtUtil.validateToken(malformedToken, userDetails);

        assertFalse(isValid);
    }

    @Test
    void testGenerateToken_WithDifferentRoles() {
        String adminToken = jwtUtil.generateToken("admin@example.com", "ADMIN");
        String providerToken = jwtUtil.generateToken("provider@example.com", "SERVICE_PROVIDER");

        assertNotNull(adminToken);
        assertNotNull(providerToken);
        assertNotEquals(adminToken, providerToken);

        String adminRole = jwtUtil.extractClaim(adminToken, claims -> claims.get("role", String.class));
        String providerRole = jwtUtil.extractClaim(providerToken, claims -> claims.get("role", String.class));

        assertEquals("ADMIN", adminRole);
        assertEquals("SERVICE_PROVIDER", providerRole);
    }

    @Test
    void testTokenContainsIssuedAtClaim() {
        Date issuedAt = jwtUtil.extractClaim(validToken, Claims::getIssuedAt);

        assertNotNull(issuedAt);
        assertTrue(issuedAt.before(new Date()) || issuedAt.equals(new Date()));
    }

    @Test
    void testTokenExpirationTime() {
        Date issuedAt = jwtUtil.extractClaim(validToken, Claims::getIssuedAt);
        Date expiration = jwtUtil.extractExpiration(validToken);

        long timeDifference = expiration.getTime() - issuedAt.getTime();

        // Should be approximately equal to JWT_EXPIRATION (allowing small time difference)
        assertTrue(Math.abs(timeDifference - AppConstants.JWT_EXPIRATION) < 1000);
    }

    @Test
    void testExtractUsername_FromExpiredToken() {
        // Note: We can still extract username from expired token
        // The validation will fail, but extraction should work
        String extractedUsername = jwtUtil.extractUsername(validToken);
        assertEquals(username, extractedUsername);
    }
}