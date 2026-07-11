package com.ticket.service.demo.controller;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.anyLong;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.ticket.service.demo.dto.InvoiceResponseDto;
import com.ticket.service.demo.dto.InvoiceWithDetailsResponseDto;
import com.ticket.service.demo.service.InvoiceService;

@ExtendWith(MockitoExtension.class)
class InvoiceControllerTest {

    private static final Long USER_ID = 1L;
    private static final Long INVOICE_ID = 202L;
    private static final Long MOVIE_ID = 101L;
    private static final double TOTAL_PAYMENT = 24.00;
    private static final LocalDate INVOICE_DATE = LocalDate.now();

    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private InvoiceController invoiceController;

    private MockMvc mockMvc;

    private InvoiceResponseDto invoiceResponseDto;
    private InvoiceWithDetailsResponseDto invoiceWithDetailsDto;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(invoiceController).build();

        // Arrange - Inicializar DTOs de respuesta
        invoiceResponseDto = new InvoiceResponseDto(INVOICE_ID, USER_ID, MOVIE_ID, INVOICE_DATE, TOTAL_PAYMENT);
        invoiceWithDetailsDto = new InvoiceWithDetailsResponseDto(
                INVOICE_ID,
                USER_ID,
                MOVIE_ID,
                INVOICE_DATE,
                TOTAL_PAYMENT,
                Collections.emptyList()
        );
    }

    @Test
    void getInvoicesByUserId_WhenInvoicesExist_ShouldReturnOkWithListOfInvoices() throws Exception {
        // Arrange
        when(invoiceService.getInvoicesByUserId(USER_ID)).thenReturn(List.of(invoiceResponseDto));

        // Act & Assert
        mockMvc.perform(get("/v1/invoices/user/{userId}", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(INVOICE_ID))
                .andExpect(jsonPath("$[0].userId").value(USER_ID))
                .andExpect(jsonPath("$[0].movieId").value(MOVIE_ID))
                .andExpect(jsonPath("$[0].totalPayment").value(TOTAL_PAYMENT));

        verify(invoiceService, times(1)).getInvoicesByUserId(USER_ID);
    }

    @Test
    void getInvoicesByUserId_WhenNoInvoicesExist_ShouldReturnOkWithEmptyList() throws Exception {
        // Arrange
        when(invoiceService.getInvoicesByUserId(USER_ID)).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/v1/invoices/user/{userId}", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));

        verify(invoiceService, times(1)).getInvoicesByUserId(USER_ID);
    }

    @Test
    void getInvoiceDetailsById_WhenInvoiceExists_ShouldReturnOkWithDetails() throws Exception {
        // Arrange
        when(invoiceService.getInvoiceDetailsById(INVOICE_ID)).thenReturn(invoiceWithDetailsDto);

        // Act & Assert
        mockMvc.perform(get("/v1/invoices/{invoiceId}", INVOICE_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(INVOICE_ID))
                .andExpect(jsonPath("$.userId").value(USER_ID))
                .andExpect(jsonPath("$.movieId").value(MOVIE_ID))
                .andExpect(jsonPath("$.totalPayment").value(TOTAL_PAYMENT))
                .andExpect(jsonPath("$.tickets", hasSize(0)));

        verify(invoiceService, times(1)).getInvoiceDetailsById(INVOICE_ID);
    }

    @Test
    void getInvoiceDetailsById_WhenInvoiceDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(invoiceService.getInvoiceDetailsById(INVOICE_ID))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));

        // Act & Assert
        mockMvc.perform(get("/v1/invoices/{invoiceId}", INVOICE_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(invoiceService, times(1)).getInvoiceDetailsById(INVOICE_ID);
    }

    @Test
    void getInvoicesByUserId_VerifiesServiceInteractionWithCorrectParameters() throws Exception {
        // Arrange
        when(invoiceService.getInvoicesByUserId(anyLong())).thenReturn(List.of(invoiceResponseDto));

        // Act
        mockMvc.perform(get("/v1/invoices/user/{userId}", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Assert
        verify(invoiceService, times(1)).getInvoicesByUserId(USER_ID);
    }
}
