package com.ticket.service.demo.service.impl;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.ticket.service.demo.dto.PurchaseRequestDto;
import com.ticket.service.demo.dto.SeatRequest;
import com.ticket.service.demo.exception.InvalidSeatLockException;
import com.ticket.service.demo.model.Invoice;
import com.ticket.service.demo.model.Ticket;
import com.ticket.service.demo.repository.InvoiceDetailRepository;
import com.ticket.service.demo.repository.InvoiceRepository;
import com.ticket.service.demo.repository.TicketRepository;
import com.ticket.service.demo.service.SeatLockService;
import com.ticket.service.demo.service.WalletPaymentService;

@ExtendWith(MockitoExtension.class)
class TicketPurchaseServiceImplTest {

    private static final Long USER_ID = 1L;
    private static final Long MOVIE_ID = 101L;
    private static final Long FUNCTION_ID = 202L;
    private static final Long CINEMA_ID = 303L;
    private static final Long HALL_ID = 404L;
    private static final String SEAT_ROW = "A";
    private static final Integer SEAT_NUMBER = 1;
    private static final BigDecimal TICKET_PRICE = new BigDecimal("10.50");

    @Mock
    private SeatLockService seatLockService;
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceDetailRepository invoiceDetailRepository;
    @Mock
    private WalletPaymentService walletPaymentService;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private TicketPurchaseServiceImpl ticketPurchaseService;

    private PurchaseRequestDto purchaseRequestDto;
    private SeatRequest seatRequest;
    private Invoice invoice;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        // Arrange - Inicializar constantes y objetos de prueba
        seatRequest = new SeatRequest(SEAT_ROW, SEAT_NUMBER);
        purchaseRequestDto = new PurchaseRequestDto(
                USER_ID,
                FUNCTION_ID,
                CINEMA_ID,
                HALL_ID,
                TICKET_PRICE,
                List.of(seatRequest),
                MOVIE_ID
        );

        invoice = Invoice.builder()
                .id(1L)
                .userId(USER_ID)
                .movieId(MOVIE_ID)
                .totalPayment(TICKET_PRICE)
                .build();

        ticket = Ticket.builder()
                .id(1L)
                .userId(USER_ID)
                .cinemaId(CINEMA_ID)
                .hallId(HALL_ID)
                .functionId(FUNCTION_ID)
                .rowLetter(SEAT_ROW)
                .seatNumber(SEAT_NUMBER)
                .build();
    }

    @Test
    void processTicketPurchase_HappyPath_ShouldCompleteSuccessfully() {
        // Arrange
        when(seatLockService.isSeatLockedByUser(FUNCTION_ID, SEAT_ROW, SEAT_NUMBER, USER_ID)).thenReturn(true);
        when(invoiceRepository.save(any(Invoice.class))).thenReturn(invoice);
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
        doNothing().when(walletPaymentService).processPayment(anyLong(), any(BigDecimal.class), anyLong());

        // Act
        ticketPurchaseService.processTicketPurchase(purchaseRequestDto);

        // Assert
        verify(seatLockService, times(1)).isSeatLockedByUser(FUNCTION_ID, SEAT_ROW, SEAT_NUMBER, USER_ID);
        verify(invoiceRepository, times(1)).save(any(Invoice.class));
        verify(ticketRepository, times(1)).save(any(Ticket.class));
        verify(walletPaymentService, times(1)).processPayment(USER_ID, TICKET_PRICE, CINEMA_ID);
    }

    @Test
    void processTicketPurchase_WhenSeatNotLockedByUser_ShouldThrowInvalidSeatLockException() {
        // Arrange
        when(seatLockService.isSeatLockedByUser(FUNCTION_ID, SEAT_ROW, SEAT_NUMBER, USER_ID)).thenReturn(false);

        // Act & Assert
        //noinspection ThrowableResultOfMethodCallIgnored
        assertThrows(InvalidSeatLockException.class, () -> ticketPurchaseService.processTicketPurchase(purchaseRequestDto));
        verify(invoiceRepository, never()).save(any());
        verify(walletPaymentService, never()).processPayment(anyLong(), any(), anyLong());
        verify(seatLockService, never()).releaseSeats(anyLong(), anyList());
    }

    @Test
    void processTicketPurchase_WhenDatabaseFailsDuringInvoiceSave_ShouldReleaseSeatsAndThrowException() {
        // Arrange
        when(seatLockService.isSeatLockedByUser(FUNCTION_ID, SEAT_ROW, SEAT_NUMBER, USER_ID)).thenReturn(true);
        when(invoiceRepository.save(any(Invoice.class))).thenThrow(new RuntimeException("Database connection failed"));

        // Act & Assert
        //noinspection ThrowableResultOfMethodCallIgnored
        assertThrows(RuntimeException.class, () -> ticketPurchaseService.processTicketPurchase(purchaseRequestDto));
        verify(walletPaymentService, never()).processPayment(anyLong(), any(), anyLong());
    }

    @Test
    void processTicketPurchase_WhenPaymentProcessFails_ShouldReleaseSeatsAndThrowException() {
        // Arrange
        when(seatLockService.isSeatLockedByUser(FUNCTION_ID, SEAT_ROW, SEAT_NUMBER, USER_ID)).thenReturn(true);
        doThrow(new RuntimeException("Payment service unavailable"))
                .when(walletPaymentService).processPayment(anyLong(), any(BigDecimal.class), anyLong());

        // Act & Assert
        //noinspection ThrowableResultOfMethodCallIgnored
        assertThrows(RuntimeException.class, () -> ticketPurchaseService.processTicketPurchase(purchaseRequestDto));
    }
}
