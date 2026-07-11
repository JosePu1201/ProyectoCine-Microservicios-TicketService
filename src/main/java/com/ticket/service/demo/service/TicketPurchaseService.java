package com.ticket.service.demo.service;

import com.ticket.service.demo.dto.PurchaseRequestDto;

/**
 * Contrato del servicio de compra de boletos de cine.
 * Orquesta la validación de bloqueos en Redis, la persistencia relacional
 * y la liberación de los bloqueos temporales al finalizar (éxito o fallo).
 */
public interface TicketPurchaseService {

    /**
     * Procesa la compra de los boletos solicitados de forma transaccional.
     * Flujo
     * 1. Valida que todos los asientos estén bloqueados en Redis por el usuario.
     * 2. Persiste en BD: ,(estado COMPRADO) e
     * 
     * 3. Libera los bloqueos de Redis en éxito; también los libera si la BD falla,
     * para devolver los asientos al estado disponible.
     *
     * Datos de la compra (usuario, función, asientos, precio
     * unitario).
     * si algún asiento no está bloqueado por el
     * usuario o el TTL expiró.
     */
    void processTicketPurchase(PurchaseRequestDto request);
}
