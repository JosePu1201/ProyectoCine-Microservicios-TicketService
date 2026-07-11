package com.ticket.service.demo.events;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor
public class NewInvoiceEvent {
    private String eventId;
    private Long userId;
    private Long movieId;
    private Long cinemaId;
    private Long hallId;
    private Long functionId;
    private double price;
    private LocalDate purchaseDate;
    private Long catTicket;
}
