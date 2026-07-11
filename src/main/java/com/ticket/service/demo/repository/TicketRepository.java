package com.ticket.service.demo.repository;

import com.ticket.service.demo.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositorio JPA para la entidad {@link Ticket}.
 * Provee métodos derivados para las consultas más frecuentes del sistema de ticketing.
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    /**
     * Recupera todos los tickets de una función de cine.
     * Usado para construir el mapa de asientos del frontend (estado COMPRADO).
     *
     * @param functionId ID de la función.
     * @return Lista de tickets; puede estar vacía si no hay compras registradas.
     */
    List<Ticket> findByFunctionId(Long functionId);

    /**
     * Cuenta la cantidad de tickets emitidos para una función de cine.
     *
     * @param functionId ID de la función.
     * @return Cantidad de tickets comprados.
     */
    long countByFunctionId(Long functionId);

    /**
     * Verifica si ya existe un ticket emitido para un asiento específico de una función.
     * Utilizado como validación previa al bloqueo en Redis para evitar doble venta.
     *
     * @param functionId ID de la función.
     * @param rowLetter  Letra de la fila del asiento.
     * @param seatNumber Número del asiento.
     * @return {@code true} si el asiento ya tiene un ticket emitido.
     */
    boolean existsByFunctionIdAndRowLetterAndSeatNumber(
            Long functionId, String rowLetter, Integer seatNumber);
}
