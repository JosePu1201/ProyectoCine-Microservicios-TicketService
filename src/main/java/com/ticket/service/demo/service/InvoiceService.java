package com.ticket.service.demo.service;

import com.ticket.service.demo.dto.InvoiceResponseDto;
import com.ticket.service.demo.dto.InvoiceWithDetailsResponseDto;
import java.util.List;

public interface InvoiceService {
    List<InvoiceResponseDto> getInvoicesByUserId(Long userId);
    InvoiceWithDetailsResponseDto getInvoiceDetailsById(Long invoiceId);
}
