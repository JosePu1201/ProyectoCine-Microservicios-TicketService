package com.ticket.service.demo.controller;

import com.ticket.service.demo.dto.PurchaseRequestDto;
import com.ticket.service.demo.service.TicketPurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el procesamiento de compras de boletos.
 * Base path: {@code /api/purchases}
 */
@RestController
@RequestMapping("/v1/purchases")
@RequiredArgsConstructor
@Tag(name = "Ticket Purchase", description = "Procesamiento transaccional de compra de boletos de cine")
public class TicketPurchaseController {

    private final TicketPurchaseService ticketPurchaseService;

    /**
     * Procesa la compra de boletos para los asientos previamente bloqueados en
     * Redis.
     * Persiste Invoice, Tickets (COMPRADO) e InvoiceDetails de forma transaccional.
     */
    @PostMapping
    @Operation(summary = "Comprar boletos", description = "Valida bloqueos en Redis, persiste la compra en BD y libera los bloqueos. "
            +
            "El userId se incluye en el cuerpo de la petición.")
    public ResponseEntity<Void> processTicketPurchase(@Valid @RequestBody PurchaseRequestDto request) {
        ticketPurchaseService.processTicketPurchase(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
