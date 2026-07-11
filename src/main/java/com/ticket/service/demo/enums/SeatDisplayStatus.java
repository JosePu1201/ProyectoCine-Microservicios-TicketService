package com.ticket.service.demo.enums;

/**
 * Estado de visualización de un asiento para el mapa de la sala en el frontend.
 * Solo se usa en DTOs de respuesta; NO se persiste en base de datos.
 */
public enum SeatDisplayStatus {
    /** El asiento tiene un ticket emitido registrado en la base de datos. */
    COMPRADO,
    /** El asiento está temporalmente reservado en Redis por un usuario en proceso de compra. */
    BLOQUEADO
}
