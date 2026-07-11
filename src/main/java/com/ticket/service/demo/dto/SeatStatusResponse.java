package com.ticket.service.demo.dto;

import com.ticket.service.demo.enums.SeatDisplayStatus;

/**
 * Response que representa el estado actual de un asiento en el mapa de la sala.
 * Consolida información de dos fuentes:
 * <ul>
 *   <li>Base de datos → estado {@code COMPRADO}</li>
 *   <li>Redis → estado {@code BLOQUEADO}</li>
 * </ul>
 *
 * @param rowLetter  Letra de la fila del asiento.
 * @param seatNumber Número del asiento.
 * @param status     Estado actual del asiento (COMPRADO o BLOQUEADO).
 */
public record SeatStatusResponse(
    String rowLetter,
    Integer seatNumber,
    SeatDisplayStatus status
) {}
