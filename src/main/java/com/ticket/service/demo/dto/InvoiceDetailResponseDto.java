package com.ticket.service.demo.dto;

import java.math.BigDecimal;

public record InvoiceDetailResponseDto(
        Long id,
        BigDecimal total,
        TicketResponseDto ticket
) {}
