package com.ticket.service.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ticket.service.demo.config.FeignConfig;
import com.ticket.service.demo.dto.UserPayRequest;
import com.ticket.service.demo.dto.WalletTransactionResponse;

@FeignClient(name = "wallet", configuration = FeignConfig.class)
public interface WalletClient {

    @PostMapping("/api/v1/transactions/ticket")
    ResponseEntity<WalletTransactionResponse> payTicket(@RequestBody UserPayRequest request);
}
