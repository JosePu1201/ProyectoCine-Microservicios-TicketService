package com.ticket.service.demo.service.impl;

import com.ticket.service.demo.dto.SeatRequest;
import com.ticket.service.demo.dto.SeatStatusResponse;
import com.ticket.service.demo.dto.SeatSummaryResponse;
import com.ticket.service.demo.enums.SeatDisplayStatus;
import com.ticket.service.demo.exception.SeatAlreadyLockedException;
import com.ticket.service.demo.exception.SeatAlreadyPurchasedException;
import com.ticket.service.demo.model.Ticket;
import com.ticket.service.demo.repository.TicketRepository;
import com.ticket.service.demo.service.SeatLockService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Implementación del servicio de bloqueo de asientos usando Redis como almacén
 * de estado temporal.
 * Sigue el patrón SETNX (SET if Not eXists) para garantizar exclusividad
 * atómica.
 *
 * <p>
 * Formato de clave Redis:
 * {@code seat:lock:{functionId}:{rowLetter}:{seatNumber}}
 */
@Service
public class SeatLockServiceImpl implements SeatLockService {

    private static final String KEY_PREFIX = "seat:lock:";

    private final StringRedisTemplate redisTemplate;
    private final TicketRepository ticketRepository;
    private final long lockTtlSeconds;

    /**
     * Constructor con inyección explícita para permitir la lectura de la propiedad
     * TTL.
     *
     * @param redisTemplate    Template de Spring para operaciones Redis con
     *                         strings.
     * @param ticketRepository Repositorio JPA para validar tickets existentes en
     *                         BD.
     * @param lockTtlSeconds   TTL del bloqueo, configurable vía
     *                         {@code app.seat.lock-ttl-seconds}.
     */
    public SeatLockServiceImpl(
            StringRedisTemplate redisTemplate,
            TicketRepository ticketRepository,
            @Value("${app.seat.lock-ttl-seconds:300}") long lockTtlSeconds) {
        this.redisTemplate = redisTemplate;
        this.ticketRepository = ticketRepository;
        this.lockTtlSeconds = lockTtlSeconds;
    }

    /**
     * {@inheritDoc}
     *
     *
     * * 1. Verifica en BD que ningún asiento tenga ya un ticket emitido.
     * 2. Itera sobre los asientos ejecutando SETNX con TTL en Redis.
     * 3. Si SETNX falla en algún asiento, revierte todos los bloqueos exitosos
     * previos
     * y lanza {@link SeatAlreadyLockedException}.
     */
    @Override
    public void lockSeats(Long userId, Long functionId, Long cinemaId, Long hallId, List<SeatRequest> seats) {
        // Paso 1: Validación previa en BD — ningún asiento debe tener ticket emitido
        validateNoExistingTickets(functionId, seats);

        // Paso 2: Intento atómico de bloqueo, registrando los éxitos para posible
        // rollback
        List<SeatRequest> successfullyLocked = new ArrayList<>();

        for (SeatRequest seat : seats) {
            String redisKey = buildRedisKey(functionId, seat.rowLetter(), seat.seatNumber());
            Boolean acquired = redisTemplate.opsForValue()
                    .setIfAbsent(redisKey, String.valueOf(userId), Duration.ofSeconds(lockTtlSeconds));

            if (Boolean.FALSE.equals(acquired)) {
                // Paso 3: Rollback — eliminar todos los bloqueos exitosos de esta petición
                rollbackLockedSeats(functionId, successfullyLocked);

                throw new SeatAlreadyLockedException(String.format(
                        "El asiento [%s-%d] de la función %d ya está bloqueado por otro usuario.",
                        seat.rowLetter(), seat.seatNumber(), functionId));
            }

            successfullyLocked.add(seat);
        }

    }

    /** */
    @Override
    public boolean isSeatLockedByUser(Long functionId, String rowLetter, Integer seatNumber, Long userId) {
        String redisKey = buildRedisKey(functionId, rowLetter, seatNumber);
        String lockedByUserId = redisTemplate.opsForValue().get(redisKey);
        return lockedByUserId != null && lockedByUserId.equals(String.valueOf(userId));
    }

    /** */
    @Override
    public void releaseSeats(Long functionId, List<SeatRequest> seats) {
        seats.forEach(seat -> {
            String redisKey = buildRedisKey(functionId, seat.rowLetter(), seat.seatNumber());
            redisTemplate.delete(redisKey);
        });

    }

    /**
     * Combina dos fuentes de datos:
     * BD: tickets con estado COMPRADO ->
     * COMPRADO
     * Redis: claves activas con el prefijo de la función ->
     * BLOQUEADO
     */
    @Override
    public List<SeatStatusResponse> getSeatStatusByFunction(Long functionId) {
        List<SeatStatusResponse> result = new ArrayList<>();

        // Fuente 1: Asientos comprados persistidos en BD
        List<Ticket> purchasedTickets = ticketRepository.findByFunctionId(functionId);
        for (Ticket ticket : purchasedTickets) {
            result.add(new SeatStatusResponse(
                    ticket.getRowLetter(),
                    ticket.getSeatNumber(),
                    SeatDisplayStatus.COMPRADO));
        }

        // Fuente 2: Asientos bloqueados temporalmente en Redis
        // Formato clave: seat:lock:{functionId}:{rowLetter}:{seatNumber}
        String pattern = KEY_PREFIX + functionId + ":*";
        Set<String> activeKeys = redisTemplate.keys(pattern);

        if (activeKeys != null) {
            for (String key : activeKeys) {
                // Parseo de la clave: [seat, lock, functionId, rowLetter, seatNumber]
                String[] parts = key.split(":");
                if (parts.length == 5) {
                    String rowLetter = parts[3];
                    Integer seatNumber = Integer.parseInt(parts[4]);
                    result.add(new SeatStatusResponse(rowLetter, seatNumber, SeatDisplayStatus.BLOQUEADO));
                }
            }
        }

        return result;
    }

    @Override
    public SeatSummaryResponse getSeatSummaryByFunction(Long functionId) {
        long comprados = ticketRepository.countByFunctionId(functionId);

        String pattern = KEY_PREFIX + functionId + ":*";
        Set<String> activeKeys = redisTemplate.keys(pattern);
        long bloqueados = activeKeys != null ? activeKeys.size() : 0;

        long total = comprados + bloqueados;

        return new SeatSummaryResponse(total, bloqueados, comprados);
    }

    /**
     * Construye la clave Redis para el bloqueo de un asiento específico.
     * Formato: {@code seat:lock:{functionId}:{rowLetter}:{seatNumber}}
     */
    private String buildRedisKey(Long functionId, String rowLetter, Integer seatNumber) {
        return KEY_PREFIX + functionId + ":" + rowLetter + ":" + seatNumber;
    }

    /**
     * Verifica en BD que ninguno de los asientos tenga ya un ticket emitido.
     *
     */
    private void validateNoExistingTickets(Long functionId, List<SeatRequest> seats) {
        for (SeatRequest seat : seats) {
            if (ticketRepository.existsByFunctionIdAndRowLetterAndSeatNumber(
                    functionId, seat.rowLetter(), seat.seatNumber())) {
                throw new SeatAlreadyPurchasedException(String.format(
                        "El asiento [%s-%d] de la función %d ya tiene un ticket emitido.",
                        seat.rowLetter(), seat.seatNumber(), functionId));
            }
        }
    }

    /**
     * Revierte (elimina de Redis) todos los bloqueos exitosos de una petición
     * fallida.
     * Garantiza la semántica de "todo o nada" en el bloqueo por lote.
     */
    private void rollbackLockedSeats(Long functionId, List<SeatRequest> lockedSeats) {
        for (SeatRequest seat : lockedSeats) {
            String redisKey = buildRedisKey(functionId, seat.rowLetter(), seat.seatNumber());
            redisTemplate.delete(redisKey);
        }
    }
}
