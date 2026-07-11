package com.ticket.service.demo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Request para bloquear múltiples asientos de forma atómica (todo o nada) en Redis.
 * Si el bloqueo de cualquier asiento falla, se revierten todos los bloqueos
 * exitosos obtenidos dentro de la misma petición.
 *
 * @param userId     ID del usuario que solicita el bloqueo.
 * @param functionId ID de la función de cine.
 * @param cinemaId   ID del cine.
 * @param hallId     ID de la sala.
 * @param seats      Lista de asientos a bloquear (mínimo 1).
 */
public record SeatLockBatchRequest(
    @NotNull Long userId,
    @NotNull Long functionId,
    @NotNull Long cinemaId,
    @NotNull Long hallId,
    @NotEmpty @Valid List<SeatRequest> seats
) {}
