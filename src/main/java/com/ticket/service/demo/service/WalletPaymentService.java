
package com.ticket.service.demo.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.ticket.service.demo.client.WalletClient;
import com.ticket.service.demo.dto.UserPayRequest;
import com.ticket.service.demo.exception.InsufficientFundsException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;

/**
 * Servicio para procesamiento de pagos en Wallet.
 */
@Service
@RequiredArgsConstructor
public class WalletPaymentService {

    private final WalletClient walletClient;

    /**
     * Procesa un pago debitando fondos de la wallet del usuario.
     */
    public void processPayment(Long userId, BigDecimal amount, Long cinemaId) {
        validatePaymentInput(userId, amount);

        try {
            UserPayRequest payRequest = new UserPayRequest(userId, amount.doubleValue(), cinemaId);
            walletClient.payTicket(payRequest);
        } catch (FeignException e) {
            handleWalletError(e);
        }
    }

    /**
     * Valida los parámetros de pago.
     */
    private void validatePaymentInput(Long userId, BigDecimal amount) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID de usuario inválido: " + userId);
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Monto de pago debe ser positivo: " + amount);
        }
    }

    /**
     * Maneja errores desde el servicio Wallet.
     */
    private void handleWalletError(FeignException e) {

        if (isClientError(e.status())) {
            throw new InsufficientFundsException();
        }

        throw new RuntimeException(
                "Error en la comunicación con el servicio de Wallet: " + e.getMessage(), e);
    }

    /**
     * Determina si el error es del cliente (4xx).
     */
    private boolean isClientError(int status) {
        return status >= 400 && status < 500;
    }
}
