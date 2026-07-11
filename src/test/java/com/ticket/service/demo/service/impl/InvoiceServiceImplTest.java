package com.ticket.service.demo.service.impl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.ticket.service.demo.dto.InvoiceResponseDto;
import com.ticket.service.demo.dto.InvoiceWithDetailsResponseDto;
import com.ticket.service.demo.mapper.InvoiceMapper;
import com.ticket.service.demo.model.Invoice;
import com.ticket.service.demo.repository.InvoiceRepository;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    // Usar un stub manual para InvoiceMapper
    private InvoiceMapper invoiceMapper = new InvoiceMapper() {
        @Override
        public InvoiceResponseDto toDto(Invoice invoice) {
            return new InvoiceResponseDto(
                invoice.getId(),
                invoice.getUserId(),
                invoice.getMovieId(),
                invoice.getDate() != null ? invoice.getDate().toLocalDate() : null,
                invoice.getTotalPayment() != null ? invoice.getTotalPayment().doubleValue() : 0.0
            );
        }

        @Override
        public java.util.List<InvoiceResponseDto> toDtoList(java.util.List<Invoice> invoices) {
            return invoices.stream().map(this::toDto).toList();
        }

        @Override
        public com.ticket.service.demo.dto.InvoiceDetailResponseDto toDto(com.ticket.service.demo.model.InvoiceDetail detail) {
            return null;
        }

        @Override
        public com.ticket.service.demo.dto.TicketResponseDto toDto(com.ticket.service.demo.model.Ticket ticket) {
            return null;
        }

        @Override
        public InvoiceWithDetailsResponseDto toWithDetailsDto(Invoice invoice) {
            return new InvoiceWithDetailsResponseDto(
                invoice.getId(),
                invoice.getUserId(),
                invoice.getMovieId(),
                invoice.getDate() != null ? invoice.getDate().toLocalDate() : null,
                invoice.getTotalPayment() != null ? invoice.getTotalPayment().doubleValue() : 0.0,
                null
            );
        }
    };

    private InvoiceServiceImpl invoiceService;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        invoiceService = new InvoiceServiceImpl(invoiceRepository, invoiceMapper);
    }

    @Test
    void getInvoicesByUserId_ReturnsList() {
        Long userId = 1L;
        List<Invoice> invoices = List.of(Invoice.builder().id(10L).userId(userId).movieId(2L).build());
        when(invoiceRepository.findByUserId(userId)).thenReturn(invoices);

        List<InvoiceResponseDto> result = invoiceService.getInvoicesByUserId(userId);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).id());
        verify(invoiceRepository).findByUserId(userId);
    }

    @Test
    void getInvoiceDetailsById_Success() {
        Long invoiceId = 10L;
        Invoice invoice = Invoice.builder().id(invoiceId).userId(1L).movieId(2L).build();
        when(invoiceRepository.findByIdWithDetailsAndTickets(invoiceId)).thenReturn(Optional.of(invoice));

        InvoiceWithDetailsResponseDto result = invoiceService.getInvoiceDetailsById(invoiceId);

        assertNotNull(result);
        assertEquals(invoiceId, result.id());
    }

    @Test
    void getInvoiceDetailsById_NotFound_ThrowsException() {
        Long invoiceId = 10L;
        when(invoiceRepository.findByIdWithDetailsAndTickets(invoiceId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> invoiceService.getInvoiceDetailsById(invoiceId));
    }
}