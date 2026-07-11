package com.ticket.service.demo.exception;

/**
 * Excepción lanzada cuando se intenta bloquear un asiento que ya tiene
 * un ticket emitido y pagado registrado en la base de datos.
 * Se utiliza como validación previa al bloqueo en Redis.
 */
public class SeatAlreadyPurchasedException extends ServiceException {

    public SeatAlreadyPurchasedException(String message) {
        super(message);
    }
}
