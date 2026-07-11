package com.ticket.service.demo.controller;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticket.service.demo.dto.SeatLockBatchRequest;
import com.ticket.service.demo.dto.SeatRequest;
import com.ticket.service.demo.dto.SeatStatusResponse;
import com.ticket.service.demo.dto.SeatSummaryResponse;
import com.ticket.service.demo.enums.SeatDisplayStatus;
import com.ticket.service.demo.exception.GlobalExceptionHandler;
import com.ticket.service.demo.exception.SeatAlreadyLockedException;
import com.ticket.service.demo.exception.SeatAlreadyPurchasedException;
import com.ticket.service.demo.service.SeatLockService;

@ExtendWith(MockitoExtension.class)
class SeatLockControllerTest {

    private static final Long USER_ID = 1L;
    private static final Long FUNCTION_ID = 101L;
    private static final Long CINEMA_ID = 202L;
    private static final Long HALL_ID = 303L;
    private static final String SEAT_ROW = "A";
    private static final Integer SEAT_NUMBER = 1;

    @Mock
    private SeatLockService seatLockService;

    @InjectMocks
    private SeatLockController seatLockController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private SeatRequest seatRequest;
    private SeatLockBatchRequest seatLockBatchRequest;
    private SeatStatusResponse seatStatusResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(seatLockController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();

        // Arrange - Inicializar DTOs
        seatRequest = new SeatRequest(SEAT_ROW, SEAT_NUMBER);
        seatLockBatchRequest = new SeatLockBatchRequest(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, List.of(seatRequest));
        seatStatusResponse = new SeatStatusResponse(SEAT_ROW, SEAT_NUMBER, SeatDisplayStatus.COMPRADO);
    }

    @Test
    void lockSeats_WhenSeatsAreAvailable_ShouldReturnCreated() throws Exception {
        // Arrange
        doNothing().when(seatLockService).lockSeats(anyLong(), anyLong(), anyLong(), anyLong(), anyList());

        // Act & Assert
        mockMvc.perform(post("/v1/seats/lock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(seatLockBatchRequest)))
                .andExpect(status().isCreated());

        verify(seatLockService, times(1)).lockSeats(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, List.of(seatRequest));
    }

    @Test
    void lockSeats_WhenSeatAlreadyLocked_ShouldReturnBadRequest() throws Exception {
        // Arrange
        doThrow(new SeatAlreadyLockedException("Seat already locked")).when(seatLockService)
                .lockSeats(anyLong(), anyLong(), anyLong(), anyLong(), anyList());

        // Act & Assert
        mockMvc.perform(post("/v1/seats/lock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(seatLockBatchRequest)))
                .andExpect(status().isConflict());

        verify(seatLockService, times(1)).lockSeats(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, List.of(seatRequest));
    }

    @Test
    void lockSeats_WhenSeatAlreadyPurchased_ShouldReturnConflict() throws Exception {
        // Arrange
        doThrow(new SeatAlreadyPurchasedException("Seat already purchased")).when(seatLockService)
                .lockSeats(anyLong(), anyLong(), anyLong(), anyLong(), anyList());

        // Act & Assert
        mockMvc.perform(post("/v1/seats/lock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(seatLockBatchRequest)))
                .andExpect(status().isConflict());

        verify(seatLockService, times(1)).lockSeats(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, List.of(seatRequest));
    }

    @Test
    void getSeatStatus_WhenSeatsExist_ShouldReturnOkWithStatusList() throws Exception {
        // Arrange
        when(seatLockService.getSeatStatusByFunction(FUNCTION_ID))
                .thenReturn(List.of(seatStatusResponse));

        // Act & Assert
        mockMvc.perform(get("/v1/seats/status/{functionId}", FUNCTION_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].rowLetter").value(SEAT_ROW))
                .andExpect(jsonPath("$[0].seatNumber").value(SEAT_NUMBER))
                .andExpect(jsonPath("$[0].status").value(SeatDisplayStatus.COMPRADO.toString()));

        verify(seatLockService, times(1)).getSeatStatusByFunction(FUNCTION_ID);
    }

    @Test
    void getSeatStatus_WhenNoSeatsExist_ShouldReturnOkWithEmptyList() throws Exception {
        // Arrange
        when(seatLockService.getSeatStatusByFunction(FUNCTION_ID)).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/v1/seats/status/{functionId}", FUNCTION_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));

        verify(seatLockService, times(1)).getSeatStatusByFunction(FUNCTION_ID);
    }

    @Test
    void lockSeats_WithMultipleSeats_ShouldReturnCreated() throws Exception {
        // Arrange
        List<SeatRequest> multipleSeats = List.of(
                new SeatRequest(SEAT_ROW, 1),
                new SeatRequest(SEAT_ROW, 2),
                new SeatRequest(SEAT_ROW, 3)
        );
        SeatLockBatchRequest multiSeatRequest = new SeatLockBatchRequest(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, multipleSeats);
        doNothing().when(seatLockService).lockSeats(anyLong(), anyLong(), anyLong(), anyLong(), anyList());

        // Act & Assert
        mockMvc.perform(post("/v1/seats/lock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(multiSeatRequest)))
                .andExpect(status().isCreated());

        verify(seatLockService, times(1)).lockSeats(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, multipleSeats);
    }

    @Test
    void getSeatSummary_ShouldReturnOkWithSummary() throws Exception {
        // Arrange
        SeatSummaryResponse summaryResponse = new SeatSummaryResponse(15L, 5L, 10L);
        when(seatLockService.getSeatSummaryByFunction(FUNCTION_ID)).thenReturn(summaryResponse);

        // Act & Assert
        mockMvc.perform(get("/v1/seats/summary/{functionId}", FUNCTION_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.total").value(15))
                .andExpect(jsonPath("$.bloqueados").value(5))
                .andExpect(jsonPath("$.comprados").value(10));

        verify(seatLockService, times(1)).getSeatSummaryByFunction(FUNCTION_ID);
    }
}
