package com.ticket.service.demo.service;

import com.ticket.service.demo.client.WalletClient;
import com.ticket.service.demo.dto.UserPayRequest;
import com.ticket.service.demo.exception.InsufficientFundsException;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletPaymentServiceTest {

    @Mock
    private WalletClient walletClient;

    @InjectMocks
    private WalletPaymentService walletPaymentService;

    @Test
    void processPayment_Success() {
        assertDoesNotThrow(() -> walletPaymentService.processPayment(1L, new BigDecimal("50.00"), 100L));
        verify(walletClient, times(1)).payTicket(any(UserPayRequest.class));
    }

    @Test
    void processPayment_InvalidUser_ThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, 
            () -> walletPaymentService.processPayment(0L, new BigDecimal("50.00"), 100L));
    }

    @Test
    void processPayment_InvalidAmount_ThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, 
            () -> walletPaymentService.processPayment(1L, new BigDecimal("-10.00"), 100L));
    }

    @Test
    void processPayment_ClientError_ThrowsInsufficientFundsException() {
        FeignException feignException = mock(FeignException.class);
        when(feignException.status()).thenReturn(400); // Bad Request (4xx)

        doThrow(feignException).when(walletClient).payTicket(any(UserPayRequest.class));

        assertThrows(InsufficientFundsException.class, 
            () -> walletPaymentService.processPayment(1L, new BigDecimal("50.00"), 100L));
    }

    @Test
    void processPayment_ServerError_ThrowsRuntimeException() {
        FeignException feignException = mock(FeignException.class);
        when(feignException.status()).thenReturn(500); // Server error (5xx)
        when(feignException.getMessage()).thenReturn("Internal Server Error");

        doThrow(feignException).when(walletClient).payTicket(any(UserPayRequest.class));

        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> walletPaymentService.processPayment(1L, new BigDecimal("50.00"), 100L));
        
        assertTrue(exception.getMessage().contains("Error en la comunicación con el servicio de Wallet"));
    }
}