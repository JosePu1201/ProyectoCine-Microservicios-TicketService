package com.ticket.service.demo.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Key;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HeaderAuthInterceptorTest {

    @InjectMocks
    private HeaderAuthInterceptor interceptor;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private String base64SecretKey;
    private Key signKey;

    @BeforeEach
    void setUp() {
        // Generate a secure 256-bit key for HMAC-SHA256
        byte[] keyBytes = new byte[32];
        new SecureRandom().nextBytes(keyBytes);
        base64SecretKey = Base64.getEncoder().encodeToString(keyBytes);
        signKey = Keys.hmacShaKeyFor(keyBytes);

        // Inject the generated secretKey into the interceptor
        ReflectionTestUtils.setField(interceptor, "secretKey", base64SecretKey);
    }

    @Test
    void preHandle_WithPublicPath_ShouldReturnTrue() throws Exception {
        // Public path: /api/v1/auth
        when(request.getRequestURI()).thenReturn("/api/v1/auth/login");
        when(request.getMethod()).thenReturn("POST");

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verifyNoInteractions(response);
    }

    @Test
    void preHandle_WithPublicPathDocumentTypesGet_ShouldReturnTrue() throws Exception {
        // Public path: /api/v1/document-types on GET method
        when(request.getRequestURI()).thenReturn("/api/v1/document-types");
        when(request.getMethod()).thenReturn("GET");

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verifyNoInteractions(response);
    }

    @Test
    void preHandle_WithPublicPathDocumentTypesPost_ShouldNotBePublicAndRequireAuth() throws Exception {
        // Non-public path (POST on /api/v1/document-types) - needs authorization header
        when(request.getRequestURI()).thenReturn("/api/v1/document-types");
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeader("Authorization")).thenReturn(null);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void preHandle_WithoutAuthorizationHeader_ShouldReturnUnauthorized() throws Exception {
        when(request.getRequestURI()).thenReturn("/api/v1/tickets");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn(null);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void preHandle_WithInvalidAuthorizationHeaderFormat_ShouldReturnUnauthorized() throws Exception {
        when(request.getRequestURI()).thenReturn("/api/v1/tickets");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn("InvalidFormatToken");

        boolean result = interceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void preHandle_WithInvalidToken_ShouldReturnUnauthorized() throws Exception {
        when(request.getRequestURI()).thenReturn("/api/v1/tickets");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid.jwt.token");

        boolean result = interceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void preHandle_WithValidServiceToken_ShouldSetServiceAttributesAndReturnTrue() throws Exception {
        String token = Jwts.builder()
                .setSubject("WalletService")
                .claim("type", "SERVICE")
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(signKey, SignatureAlgorithm.HS256)
                .compact();

        when(request.getRequestURI()).thenReturn("/api/v1/tickets");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verify(request).setAttribute("service", "WalletService");
        verify(request).setAttribute("authType", "SERVICE");
    }

    @Test
    void preHandle_WithValidServiceTokenMissingSubject_ShouldReturnUnauthorized() throws Exception {
        String token = Jwts.builder()
                .claim("type", "SERVICE")
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(signKey, SignatureAlgorithm.HS256)
                .compact();

        when(request.getRequestURI()).thenReturn("/api/v1/tickets");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void preHandle_WithValidUserTokenWithListRoles_ShouldSetUserAttributesAndReturnTrue() throws Exception {
        String token = Jwts.builder()
                .claim("userId", 42L)
                .claim("roles", List.of("ROLE_USER", "ROLE_ADMIN"))
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(signKey, SignatureAlgorithm.HS256)
                .compact();

        when(request.getRequestURI()).thenReturn("/api/v1/tickets");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verify(request).setAttribute("userId", 42L);
        verify(request).setAttribute("roles", List.of("ROLE_USER", "ROLE_ADMIN"));
    }

    @Test
    void preHandle_WithValidUserTokenWithSingleRole_ShouldSetUserAttributesAndReturnTrue() throws Exception {
        String token = Jwts.builder()
                .claim("userId", 99L)
                .claim("roles", "ROLE_USER")
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(signKey, SignatureAlgorithm.HS256)
                .compact();

        when(request.getRequestURI()).thenReturn("/api/v1/tickets");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verify(request).setAttribute("userId", 99L);
        verify(request).setAttribute("roles", List.of("ROLE_USER"));
    }
}
