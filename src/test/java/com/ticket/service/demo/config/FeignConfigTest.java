package com.ticket.service.demo.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeignConfigTest {

    private final FeignConfig feignConfig = new FeignConfig();

    private RequestInterceptor interceptor;

    @Mock
    private ServletRequestAttributes servletRequestAttributes;

    @Mock
    private HttpServletRequest httpServletRequest;

    @Mock
    private RequestTemplate requestTemplate;

    @BeforeEach
    void setUp() {
        interceptor = feignConfig.requestInterceptor();
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void requestInterceptor_WhenRequestContextIsNull_ShouldNotAddHeader() {
        // Arrange
        RequestContextHolder.setRequestAttributes(null);

        // Act
        interceptor.apply(requestTemplate);

        // Assert
        verifyNoInteractions(requestTemplate);
    }

    @Test
    void requestInterceptor_WhenRequestContextExistsButNoAuthHeader_ShouldNotAddHeader() {
        // Arrange
        when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);
        when(httpServletRequest.getHeader("Authorization")).thenReturn(null);
        RequestContextHolder.setRequestAttributes(servletRequestAttributes);

        // Act
        interceptor.apply(requestTemplate);

        // Assert
        verifyNoInteractions(requestTemplate);
    }

    @Test
    void requestInterceptor_WhenRequestContextExistsWithAuthHeader_ShouldAddHeader() {
        // Arrange
        String authHeader = "Bearer dummy-token-xyz";
        when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);
        when(httpServletRequest.getHeader("Authorization")).thenReturn(authHeader);
        RequestContextHolder.setRequestAttributes(servletRequestAttributes);

        // Act
        interceptor.apply(requestTemplate);

        // Assert
        verify(requestTemplate).header("Authorization", authHeader);
    }

    @Test
    void testRequestInterceptorBeanCreation() {
        assertNotNull(interceptor);
    }
}
