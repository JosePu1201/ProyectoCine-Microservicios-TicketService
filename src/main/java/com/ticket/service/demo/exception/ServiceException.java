package com.ticket.service.demo.exception;

/**
 * Excepción base para todos los errores de negocio del servicio de tickets.
 * Es una RuntimeException (unchecked) para simplificar el manejo en la capa de servicios.
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }
}
