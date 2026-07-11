package com.ticket.service.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO representing the request payload to lock a seat.
 */
public record SeatLockRequest(
    @NotNull(message = "El showId es obligatorio") Long showId,
    @NotBlank(message = "La fila (posX) es obligatoria") String posX,
    @NotBlank(message = "La columna (posY) es obligatoria") String posY,
    @NotNull(message = "El userId es obligatorio") Long userId
) {}
