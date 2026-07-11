package com.ticket.service.demo.dto;

import java.time.LocalDate;
import java.util.List;

public record InvoiceWithDetailsResponseDto(
        Long id,
        Long userId,
        Long movieId,
        LocalDate date,
        double totalPayment,
        List<TicketResponseDto> tickets
) {}
