package com.ticket.service.demo.controller;

import com.ticket.service.demo.dto.InvoiceResponseDto;
import com.ticket.service.demo.dto.InvoiceWithDetailsResponseDto;
import com.ticket.service.demo.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoice", description = "Operaciones relacionadas con las facturas de compra")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping("/user/{userId}")
    @Operation(summary = "Listar facturas por usuario", description = "Obtiene todas las facturas de un usuario con sus detalles y boletos asociados.")
    public ResponseEntity<List<InvoiceResponseDto>> getInvoicesByUserId(@PathVariable Long userId) {
        List<InvoiceResponseDto> invoices = invoiceService.getInvoicesByUserId(userId);
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/{invoiceId}")
    @Operation(summary = "Obtener detalle de factura por ID", description = "Obtiene una factura por su ID con todos sus boletos asociados.")
    public ResponseEntity<InvoiceWithDetailsResponseDto> getInvoiceDetailsById(@PathVariable Long invoiceId) {
        InvoiceWithDetailsResponseDto invoiceDetails = invoiceService.getInvoiceDetailsById(invoiceId);
        return ResponseEntity.ok(invoiceDetails);
    }
}
