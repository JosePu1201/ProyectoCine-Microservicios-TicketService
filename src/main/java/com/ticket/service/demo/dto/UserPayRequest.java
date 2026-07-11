package com.ticket.service.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Value;

@Value
public class UserPayRequest {
    @NotNull(message = "el id del usuario es requerido")
    @Positive(message = "El id debe de ser positivo")
    private Long userId;

    @NotNull(message = "El monto es requerido")
    @Positive(message = "El monto debe de ser positivo")
    private Double price;

    private Long cinemaId;
}
