package com.ticket.service.demo.controller;

import com.ticket.service.demo.dto.SeatLockBatchRequest;
import com.ticket.service.demo.dto.SeatStatusResponse;
import com.ticket.service.demo.dto.SeatSummaryResponse;
import com.ticket.service.demo.service.SeatLockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para la gestión de bloqueos de asientos y el mapa de
 * estados.
 * Base path: {@code /api/seats}
 */
@RestController
@RequestMapping("/v1/seats")
@RequiredArgsConstructor
@Tag(name = "Seat Management", description = "Bloqueo atómico de asientos y mapa de estados para el frontend")
public class SeatLockController {

    private final SeatLockService seatLockService;

    /**
     * Bloquea múltiples asientos de forma atómica (todo o nada).
     * Si algún asiento falla, revierte todos los bloqueos exitosos de la petición.
     */
    @PostMapping("/lock")
    @Operation(summary = "Bloquear asientos (Todo o Nada)", description = "Intenta bloquear todos los asientos de la lista atómicamente. "
            +
            "Valida primero en BD y luego ejecuta SETNX en Redis. " +
            "Si algún asiento falla, se revierten los demás bloqueos de esta petición.")
    public ResponseEntity<Void> lockSeats(@Valid @RequestBody SeatLockBatchRequest request) {
        seatLockService.lockSeats(
                request.userId(),
                request.functionId(),
                request.cinemaId(),
                request.hallId(),
                request.seats());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * Devuelve el mapa de estados de todos los asientos ocupados o bloqueados de
     * una función.
     * Combina datos de BD (COMPRADO) y Redis (BLOQUEADO).
     */
    @GetMapping("/status/{functionId}")
    @Operation(summary = "Mapa de estados de asientos", description = "Devuelve asientos con estado COMPRADO (desde BD) o BLOQUEADO (desde Redis) para una función.")
    public ResponseEntity<List<SeatStatusResponse>> getSeatStatus(
            @Parameter(description = "ID de la función de cine") @PathVariable Long functionId) {
        List<SeatStatusResponse> statusList = seatLockService.getSeatStatusByFunction(functionId);
        return ResponseEntity.ok(statusList);
    }

    /**
     * Devuelve el resumen de asientos ocupados (bloqueados + comprados) para una función.
     */
    @GetMapping("/summary/{functionId}")
    @Operation(summary = "Resumen de cantidad de asientos", description = "Devuelve la cantidad total, bloqueados y comprados para una función.")
    public ResponseEntity<SeatSummaryResponse> getSeatSummary(
            @Parameter(description = "ID de la función de cine") @PathVariable Long functionId) {
        SeatSummaryResponse summary = seatLockService.getSeatSummaryByFunction(functionId);
        return ResponseEntity.ok(summary);
    }
}
