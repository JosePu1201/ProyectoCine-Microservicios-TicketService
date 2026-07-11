package com.ticket.service.demo.dto;

public record InvoiceDetail(
        Long id,
        Long invoiceId,
        double price,
        int quantity,
        Long ticketId) {

}
