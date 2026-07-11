package com.ticket.service.demo.controller;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticket.service.demo.dto.PurchaseRequestDto;
import com.ticket.service.demo.dto.SeatRequest;
import com.ticket.service.demo.exception.GlobalExceptionHandler;
import com.ticket.service.demo.exception.InvalidSeatLockException;
import com.ticket.service.demo.service.TicketPurchaseService;

@ExtendWith(MockitoExtension.class)
class TicketPurchaseControllerTest {

    private static final Long USER_ID = 1L;
    private static final Long FUNCTION_ID = 101L;
    private static final Long CINEMA_ID = 202L;
    private static final Long HALL_ID = 303L;
    private static final Long MOVIE_ID = 101L;
    private static final String SEAT_ROW = "A";
    private static final Integer SEAT_NUMBER = 1;
    private static final BigDecimal TICKET_PRICE = new BigDecimal("10.50");

    @Mock
    private TicketPurchaseService ticketPurchaseService;

    @InjectMocks
    private TicketPurchaseController ticketPurchaseController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private PurchaseRequestDto purchaseRequestDto;
    private SeatRequest seatRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ticketPurchaseController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();

        // Arrange - Inicializar DTOs
        seatRequest = new SeatRequest(SEAT_ROW, SEAT_NUMBER);
        purchaseRequestDto = new PurchaseRequestDto(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, TICKET_PRICE, List.of(seatRequest), MOVIE_ID);
    }

    @Test
    void processTicketPurchase_WhenValidRequest_ShouldReturnCreated() throws Exception {
        // Arrange
        doNothing().when(ticketPurchaseService).processTicketPurchase(any(PurchaseRequestDto.class));

        // Act & Assert
        mockMvc.perform(post("/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(purchaseRequestDto)))
                .andExpect(status().isCreated());

        verify(ticketPurchaseService, times(1)).processTicketPurchase(purchaseRequestDto);
    }

    @Test
    void processTicketPurchase_WhenSeatNotLocked_ShouldReturnBadRequest() throws Exception {
        // Arrange
        doThrow(new InvalidSeatLockException("Seat is not locked by this user")).when(ticketPurchaseService)
                .processTicketPurchase(any(PurchaseRequestDto.class));

        // Act & Assert
        mockMvc.perform(post("/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(purchaseRequestDto)))
                .andExpect(status().isBadRequest());

        verify(ticketPurchaseService, times(1)).processTicketPurchase(purchaseRequestDto);
    }

    @Test
    void processTicketPurchase_WhenDatabaseError_ShouldReturnInternalServerError() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Database connection failed")).when(ticketPurchaseService)
                .processTicketPurchase(any(PurchaseRequestDto.class));

        // Act & Assert
        mockMvc.perform(post("/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(purchaseRequestDto)))
                .andExpect(status().isInternalServerError());

        verify(ticketPurchaseService, times(1)).processTicketPurchase(purchaseRequestDto);
    }

    @Test
    void processTicketPurchase_WithMultipleSeats_ShouldReturnCreated() throws Exception {
        // Arrange
        List<SeatRequest> multipleSeats = List.of(
                new SeatRequest(SEAT_ROW, 1),
                new SeatRequest(SEAT_ROW, 2)
        );
        PurchaseRequestDto multiSeatPurchase = new PurchaseRequestDto(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, TICKET_PRICE, multipleSeats, MOVIE_ID);
        doNothing().when(ticketPurchaseService).processTicketPurchase(any(PurchaseRequestDto.class));

        // Act & Assert
        mockMvc.perform(post("/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(multiSeatPurchase)))
                .andExpect(status().isCreated());

        verify(ticketPurchaseService, times(1)).processTicketPurchase(multiSeatPurchase);
    }

    @Test
    void processTicketPurchase_VerifiesServiceInteractionWithCorrectRequest() throws Exception {
        // Arrange
        doNothing().when(ticketPurchaseService).processTicketPurchase(any(PurchaseRequestDto.class));

        // Act
        mockMvc.perform(post("/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(purchaseRequestDto)))
                .andExpect(status().isCreated());

        // Assert
        verify(ticketPurchaseService, times(1)).processTicketPurchase(any(PurchaseRequestDto.class));
    }
}
