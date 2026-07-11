package com.ticket.service.demo.exception;

public class SeatAlreadyLockedException extends ServiceException {

    public SeatAlreadyLockedException(String message) {
        super(message);
    }
}
