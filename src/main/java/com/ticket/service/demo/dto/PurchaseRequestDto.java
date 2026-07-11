package com.ticket.service.demo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

/**
 * Request para procesar la compra de boletos de una función de cine.
 * El {@code userId} se incluye en el cuerpo (no en la URL) por coherencia REST.
 *
 * @param userId      ID del usuario que realiza la compra.
 * @param functionId  ID de la función de cine.
 * @param cinemaId    ID del cine.
 * @param hallId      ID de la sala.
 * @param ticketPrice Precio unitario por boleto (debe ser positivo).
 * @param seats       Lista de asientos a comprar (mínimo 1).
 */
public record PurchaseRequestDto(
        @NotNull Long userId,
        @NotNull Long functionId,
        @NotNull Long cinemaId,
        @NotNull Long hallId,
        @NotNull @Positive BigDecimal ticketPrice,
        @NotEmpty @Valid List<SeatRequest> seats,
        @NotNull Long movieId) {
}
