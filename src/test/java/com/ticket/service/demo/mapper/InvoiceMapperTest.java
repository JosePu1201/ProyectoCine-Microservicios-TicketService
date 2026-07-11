package com.ticket.service.demo.mapper;

import com.ticket.service.demo.dto.InvoiceDetailResponseDto;
import com.ticket.service.demo.dto.InvoiceResponseDto;
import com.ticket.service.demo.dto.InvoiceWithDetailsResponseDto;
import com.ticket.service.demo.dto.TicketResponseDto;
import com.ticket.service.demo.enums.TicketStatus;
import com.ticket.service.demo.model.Invoice;
import com.ticket.service.demo.model.InvoiceDetail;
import com.ticket.service.demo.model.Ticket;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceMapperTest {

    private final InvoiceMapper mapper = InvoiceMapper.INSTANCE;

    @Test
    void toDto_WithValidInvoice_ShouldMapCorrectly() {
        LocalDateTime now = LocalDateTime.now();
        Invoice invoice = Invoice.builder()
                .id(1L)
                .userId(10L)
                .movieId(100L)
                .date(now)
                .totalPayment(new BigDecimal("50.00"))
                .build();

        InvoiceResponseDto dto = mapper.toDto(invoice);

        assertNotNull(dto);
        assertEquals(1L, dto.id());
        assertEquals(10L, dto.userId());
        assertEquals(100L, dto.movieId());
        assertEquals(now.toLocalDate(), dto.date());
        assertEquals(50.00, dto.totalPayment());
    }

    @Test
    void toDto_WithNullInvoice_ShouldReturnNull() {
        assertNull(mapper.toDto((Invoice) null));
    }

    @Test
    void toDtoList_WithValidInvoices_ShouldMapCorrectly() {
        LocalDateTime now = LocalDateTime.now();
        Invoice invoice1 = Invoice.builder()
                .id(1L)
                .userId(10L)
                .movieId(100L)
                .date(now)
                .totalPayment(new BigDecimal("50.00"))
                .build();
        Invoice invoice2 = Invoice.builder()
                .id(2L)
                .userId(10L)
                .movieId(200L)
                .date(now)
                .totalPayment(new BigDecimal("30.00"))
                .build();

        List<InvoiceResponseDto> dtoList = mapper.toDtoList(List.of(invoice1, invoice2));

        assertNotNull(dtoList);
        assertEquals(2, dtoList.size());
        assertEquals(1L, dtoList.get(0).id());
        assertEquals(2L, dtoList.get(1).id());
    }

    @Test
    void toDtoList_WithNullInvoices_ShouldReturnNull() {
        assertNull(mapper.toDtoList(null));
    }

    @Test
    void toDto_WithValidInvoiceDetail_ShouldMapCorrectly() {
        Ticket ticket = Ticket.builder()
                .id(5L)
                .userId(10L)
                .cinemaId(2L)
                .hallId(3L)
                .functionId(4L)
                .rowLetter("B")
                .seatNumber(12)
                .purchaseDate(LocalDateTime.now())
                .status(TicketStatus.COMPRADO)
                .build();

        InvoiceDetail detail = InvoiceDetail.builder()
                .id(1L)
                .total(new BigDecimal("15.50"))
                .ticket(ticket)
                .build();

        InvoiceDetailResponseDto dto = mapper.toDto(detail);

        assertNotNull(dto);
        assertEquals(1L, dto.id());
        assertEquals(new BigDecimal("15.50"), dto.total());
        assertNotNull(dto.ticket());
        assertEquals(5L, dto.ticket().id());
        assertEquals("B", dto.ticket().rowLetter());
        assertEquals(12, dto.ticket().seatNumber());
    }

    @Test
    void toDto_WithNullInvoiceDetail_ShouldReturnNull() {
        assertNull(mapper.toDto((InvoiceDetail) null));
    }

    @Test
    void toDto_WithValidTicket_ShouldMapCorrectly() {
        LocalDateTime purchaseDate = LocalDateTime.now();
        Ticket ticket = Ticket.builder()
                .id(5L)
                .userId(10L)
                .cinemaId(2L)
                .hallId(3L)
                .functionId(4L)
                .rowLetter("B")
                .seatNumber(12)
                .purchaseDate(purchaseDate)
                .status(TicketStatus.COMPRADO)
                .build();

        TicketResponseDto dto = mapper.toDto(ticket);

        assertNotNull(dto);
        assertEquals(5L, dto.id());
        assertEquals(10L, dto.userId());
        assertEquals(2L, dto.cinemaId());
        assertEquals(3L, dto.hallId());
        assertEquals(4L, dto.functionId());
        assertEquals("B", dto.rowLetter());
        assertEquals(12, dto.seatNumber());
        assertEquals(purchaseDate, dto.purchaseDate());
        assertEquals(TicketStatus.COMPRADO, dto.status());
    }

    @Test
    void toDto_WithNullTicket_ShouldReturnNull() {
        assertNull(mapper.toDto((Ticket) null));
    }

    @Test
    void toWithDetailsDto_WithValidInvoice_ShouldMapCorrectly() {
        LocalDateTime now = LocalDateTime.now();
        Ticket ticket = Ticket.builder()
                .id(5L)
                .userId(10L)
                .cinemaId(2L)
                .hallId(3L)
                .functionId(4L)
                .rowLetter("B")
                .seatNumber(12)
                .purchaseDate(now)
                .status(TicketStatus.COMPRADO)
                .build();

        Invoice invoice = Invoice.builder()
                .id(1L)
                .userId(10L)
                .movieId(100L)
                .date(now)
                .totalPayment(new BigDecimal("50.00"))
                .details(new ArrayList<>())
                .build();

        InvoiceDetail detail = InvoiceDetail.builder()
                .id(1L)
                .total(new BigDecimal("50.00"))
                .ticket(ticket)
                .invoice(invoice)
                .build();

        invoice.getDetails().add(detail);

        InvoiceWithDetailsResponseDto dto = mapper.toWithDetailsDto(invoice);

        assertNotNull(dto);
        assertEquals(1L, dto.id());
        assertEquals(10L, dto.userId());
        assertEquals(100L, dto.movieId());
        assertEquals(now.toLocalDate(), dto.date());
        assertEquals(50.00, dto.totalPayment());
        assertNotNull(dto.tickets());
        assertEquals(1, dto.tickets().size());
        assertEquals(5L, dto.tickets().get(0).id());
    }

    @Test
    void toWithDetailsDto_WithNullInvoice_ShouldReturnNull() {
        assertNull(mapper.toWithDetailsDto(null));
    }

    @Test
    void mapDetailsToTickets_WithNullDetails_ShouldReturnNull() {
        assertNull(mapper.mapDetailsToTickets(null));
    }
}
