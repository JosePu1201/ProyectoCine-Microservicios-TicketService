package com.ticket.service.demo.service.impl;

import com.ticket.service.demo.config.RabbitConfig;
import com.ticket.service.demo.dto.PurchaseRequestDto;
import com.ticket.service.demo.dto.SeatRequest;
import com.ticket.service.demo.enums.TicketStatus;
import com.ticket.service.demo.events.NewInvoiceEvent;
import com.ticket.service.demo.events.NewTicketEvent;
import com.ticket.service.demo.exception.InvalidSeatLockException;
import com.ticket.service.demo.model.Invoice;
import com.ticket.service.demo.model.InvoiceDetail;
import com.ticket.service.demo.model.Ticket;
import com.ticket.service.demo.repository.InvoiceDetailRepository;
import com.ticket.service.demo.repository.InvoiceRepository;
import com.ticket.service.demo.repository.TicketRepository;
import com.ticket.service.demo.service.SeatLockService;
import com.ticket.service.demo.service.TicketPurchaseService;
import com.ticket.service.demo.service.WalletPaymentService;

import lombok.RequiredArgsConstructor;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Implementación del servicio de compra de boletos de cine.
 *
 */
@Service
@RequiredArgsConstructor
public class TicketPurchaseServiceImpl implements TicketPurchaseService {

    private final SeatLockService seatLockService;
    private final TicketRepository ticketRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceDetailRepository invoiceDetailRepository;
    private final WalletPaymentService walletPaymentService;
    private final RabbitTemplate rabbitTemplate;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void processTicketPurchase(PurchaseRequestDto request) {
        Long userId = request.userId();
        Long functionId = request.functionId();
        List<SeatRequest> seats = request.seats();

        // Paso 1: Todos los asientos deben estar bloqueados en Redis por este usuario
        validateAllSeatsLockedByUser(userId, functionId, seats);

        try {
            // Paso 2: Persistencia relacional dentro de la transacción
            Invoice invoice = createAndSaveInvoice(userId, request);
            createAndSaveTicketsWithDetails(userId, request, invoice);
            walletPaymentService.processPayment(userId,
                    request.ticketPrice().multiply(BigDecimal.valueOf(seats.size())), request.cinemaId());
            // Paso 3 (éxito): Liberar bloqueos de Redis tras persistencia exitosa
            seatLockService.releaseSeats(functionId, seats);

        } catch (Exception dbException) {
            // Paso 3 (fallo de BD): Liberar bloqueos para devolver los asientos al estado
            // disponible
            seatLockService.releaseSeats(functionId, seats);
            // Re-lanzar para que @Transactional ejecute el rollback de la transacción
            throw dbException;
        }
    }

    // ─── Métodos privados de apoyo ─────────────────────────────────────────────

    /**
     * Verifica que cada asiento esté bloqueado en Redis por el {@code userId}
     * indicado.
     * Si alguno no lo está (TTL expirado o bloqueado por otro usuario), lanza
     * excepción.
     *
     * @throws InvalidSeatLockException si la validación falla para algún asiento.
     */
    private void validateAllSeatsLockedByUser(Long userId, Long functionId, List<SeatRequest> seats) {
        for (SeatRequest seat : seats) {
            boolean isOwned = seatLockService.isSeatLockedByUser(
                    functionId, seat.rowLetter(), seat.seatNumber(), userId);
            if (!isOwned) {
                throw new InvalidSeatLockException(String.format(
                        "El bloqueo del asiento [%s-%d] de la función %d ha expirado o pertenece a otro usuario.",
                        seat.rowLetter(), seat.seatNumber(), functionId));
            }
        }
    }

    /**
     * Crea y persiste la cabecera de la factura ({@link Invoice}).
     * Total calculado = precio unitario × cantidad de asientos.
     */
    private Invoice createAndSaveInvoice(Long userId, PurchaseRequestDto request) {
        BigDecimal total = request.ticketPrice()
                .multiply(BigDecimal.valueOf(request.seats().size()));

        Invoice invoice = Invoice.builder()
                .userId(userId)
                .movieId(request.movieId())
                .totalPayment(total)
                .details(new ArrayList<>())
                .build();

        sendNewInvoiceEvent(userId, request.movieId(), request.hallId(), request.functionId(),
                total.doubleValue(), (long) request.seats().size(), request.cinemaId());
        return invoiceRepository.save(invoice);
    }

    /**
     * Para cada asiento: crea el {@link Ticket} (estado COMPRADO) y el
     * {@link InvoiceDetail} asociado.
     * Ambas entidades se guardan dentro de la misma transacción activa.
     */
    private void createAndSaveTicketsWithDetails(Long userId, PurchaseRequestDto request, Invoice invoice) {
        for (SeatRequest seat : request.seats()) {
            Ticket ticket = Ticket.builder()
                    .userId(userId)
                    .cinemaId(request.cinemaId())
                    .hallId(request.hallId())
                    .functionId(request.functionId())
                    .rowLetter(seat.rowLetter())
                    .seatNumber(seat.seatNumber())
                    .purchaseDate(LocalDateTime.now())
                    .status(TicketStatus.COMPRADO)
                    .build();
            ticket = ticketRepository.save(ticket);

            InvoiceDetail detail = InvoiceDetail.builder()
                    .invoice(invoice)
                    .ticket(ticket)
                    .total(request.ticketPrice())
                    .build();
            invoiceDetailRepository.save(detail);
        }

    }

    private void sendNewInvoiceEvent(Long userId, Long movieId, Long hallId, Long functionId, double price,
            Long catTicket, Long cinemaId) {
        NewInvoiceEvent event = new NewInvoiceEvent(
                UUID.randomUUID().toString(),
                userId,
                movieId,
                cinemaId,
                hallId,
                functionId,
                price,
                LocalDate.now(),
                catTicket);
        rabbitTemplate.convertAndSend(RabbitConfig.INVOICE_EXCHANGE, RabbitConfig.INVOICE_ROUTING_KEY, event);
    }
}
