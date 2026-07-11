package com.ticket.service.demo.dto;

import java.time.LocalDate;

public record InvoiceResponseDto(
        Long id, Long userId, Long movieId, LocalDate date, double totalPayment) {

}
