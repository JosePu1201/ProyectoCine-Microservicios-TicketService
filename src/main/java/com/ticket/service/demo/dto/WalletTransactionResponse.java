package com.ticket.service.demo.dto;

import lombok.Value;
import java.time.LocalDateTime;

@Value
public class WalletTransactionResponse {
    private Long id;
    private LocalDateTime createdAt;
    private Double amount;
    private Long createdBy;
}
