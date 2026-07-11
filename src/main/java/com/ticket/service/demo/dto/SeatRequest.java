package com.ticket.service.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Record que representa la posición de un asiento dentro de una sala de cine.
 * Usado tanto en el bloqueo por lote como en la solicitud de compra.
 *
 * @param rowLetter  Letra de la fila del asiento (ej. "A", "B"). Máximo 2 caracteres.
 * @param seatNumber Número del asiento dentro de la fila.
 */
public record SeatRequest(
    @NotBlank @Size(max = 2) String rowLetter,
    @NotNull Integer seatNumber
) {}
