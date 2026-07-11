package com.ticket.service.demo.service.impl;

import com.ticket.service.demo.dto.InvoiceResponseDto;
import com.ticket.service.demo.dto.InvoiceWithDetailsResponseDto;
import com.ticket.service.demo.mapper.InvoiceMapper;
import com.ticket.service.demo.model.Invoice;
import com.ticket.service.demo.repository.InvoiceRepository;
import com.ticket.service.demo.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceMapper invoiceMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponseDto> getInvoicesByUserId(Long userId) {
        List<Invoice> invoices = invoiceRepository.findByUserId(userId);
        return invoiceMapper.toDtoList(invoices);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceWithDetailsResponseDto getInvoiceDetailsById(Long invoiceId) {
        Invoice invoice = invoiceRepository.findByIdWithDetailsAndTickets(invoiceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Factura no encontrada"));
        return invoiceMapper.toWithDetailsDto(invoice);
    }
}
