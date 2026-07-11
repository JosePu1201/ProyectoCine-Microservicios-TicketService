package com.ticket.service.demo.service;

import com.ticket.service.demo.dto.SeatRequest;
import com.ticket.service.demo.dto.SeatStatusResponse;
import com.ticket.service.demo.dto.SeatSummaryResponse;

import java.util.List;

/**
 * Contrato del servicio de bloqueo temporal de asientos mediante Redis.
 */
public interface SeatLockService {

    /**
     * Bloquea múltiples asientos de forma atómica (todo o nada) en Redis.
     * Primero valida en BD que ningún asiento tenga ya ticket emitido.
     */
    void lockSeats(Long userId, Long functionId, Long cinemaId, Long hallId, List<SeatRequest> seats);

    /**
     * Verifica si un asiento está bloqueado actualmente por un usuario específico.
     */
    boolean isSeatLockedByUser(Long functionId, String rowLetter, Integer seatNumber, Long userId);

    /**
     * Libera los bloqueos de Redis para una lista de asientos de una función.
     */
    void releaseSeats(Long functionId, List<SeatRequest> seats);

    /**
     * Devuelve el mapa de estados de asientos para una función, combinando BD y
     * Redis.
     */
    List<SeatStatusResponse> getSeatStatusByFunction(Long functionId);

    /**
     * Devuelve el resumen de asientos ocupados (bloqueados y comprados) para una
     * función.
     */
    SeatSummaryResponse getSeatSummaryByFunction(Long functionId);
}
