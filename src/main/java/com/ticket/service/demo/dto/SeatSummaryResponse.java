package com.ticket.service.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resumen de cantidad de asientos para una función específica.
 */
@Schema(description = "Resumen de cantidad de asientos bloqueados y comprados para una función")
public record SeatSummaryResponse(
    @Schema(description = "Total de asientos ocupados (bloqueados + comprados)")
    long total,

    @Schema(description = "Cantidad de asientos bloqueados temporalmente en Redis")
    long bloqueados,

    @Schema(description = "Cantidad de asientos comprados en Base de Datos")
    long comprados
) {}
