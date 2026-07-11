package com.ticket.service.demo.dto;

import com.ticket.service.demo.enums.TicketStatus;
import java.time.LocalDateTime;

public record TicketResponseDto(
        Long id,
        Long userId,
        Long cinemaId,
        Long hallId,
        Long functionId,
        String rowLetter,
        Integer seatNumber,
        LocalDateTime purchaseDate,
        TicketStatus status
) {}
