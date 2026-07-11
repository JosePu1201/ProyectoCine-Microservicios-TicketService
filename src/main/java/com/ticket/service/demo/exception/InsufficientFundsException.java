package com.ticket.service.demo.exception;

public class InsufficientFundsException extends ServiceException {
    public InsufficientFundsException() {
        super("Insuficientes fondos");
    }

}
