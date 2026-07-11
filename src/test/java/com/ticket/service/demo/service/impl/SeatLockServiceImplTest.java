package com.ticket.service.demo.service.impl;

import com.ticket.service.demo.dto.SeatRequest;
import com.ticket.service.demo.dto.SeatStatusResponse;
import com.ticket.service.demo.dto.SeatSummaryResponse;
import com.ticket.service.demo.enums.SeatDisplayStatus;
import com.ticket.service.demo.exception.SeatAlreadyLockedException;
import com.ticket.service.demo.exception.SeatAlreadyPurchasedException;
import com.ticket.service.demo.model.Ticket;
import com.ticket.service.demo.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeatLockServiceImplTest {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private TicketRepository ticketRepository;

    private SeatLockServiceImpl seatLockService;

    private final Long USER_ID = 1L;
    private final Long FUNCTION_ID = 100L;
    private final Long CINEMA_ID = 10L;
    private final Long HALL_ID = 5L;
    private final long TTL = 300L;

    @BeforeEach
    void setUp() {
        seatLockService = new SeatLockServiceImpl(redisTemplate, ticketRepository, TTL);
    }

    @Test
    void lockSeats_Success() {
        List<SeatRequest> seats = List.of(new SeatRequest("A", 1), new SeatRequest("A", 2));

        when(ticketRepository.existsByFunctionIdAndRowLetterAndSeatNumber(anyLong(), anyString(), anyInt()))
                .thenReturn(false);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), eq(String.valueOf(USER_ID)), eq(Duration.ofSeconds(TTL))))
                .thenReturn(true);

        assertDoesNotThrow(() -> seatLockService.lockSeats(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, seats));
        verify(valueOperations, times(2)).setIfAbsent(anyString(), anyString(), any(Duration.class));
    }

    @Test
    void lockSeats_AlreadyPurchasedInDB_ThrowsException() {
        List<SeatRequest> seats = List.of(new SeatRequest("A", 1));
        when(ticketRepository.existsByFunctionIdAndRowLetterAndSeatNumber(FUNCTION_ID, "A", 1)).thenReturn(true);

        assertThrows(SeatAlreadyPurchasedException.class,
                () -> seatLockService.lockSeats(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, seats));
        verify(redisTemplate, never()).opsForValue();
    }

    @Test
    void lockSeats_AlreadyLockedInRedis_ThrowsExceptionAndRollbacks() {
        List<SeatRequest> seats = List.of(new SeatRequest("A", 1), new SeatRequest("A", 2));

        when(ticketRepository.existsByFunctionIdAndRowLetterAndSeatNumber(anyLong(), anyString(), anyInt()))
                .thenReturn(false);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // El primero tiene éxito, el segundo falla
        when(valueOperations.setIfAbsent(contains("A:1"), anyString(), any(Duration.class))).thenReturn(true);
        when(valueOperations.setIfAbsent(contains("A:2"), anyString(), any(Duration.class))).thenReturn(false);

        assertThrows(SeatAlreadyLockedException.class,
                () -> seatLockService.lockSeats(USER_ID, FUNCTION_ID, CINEMA_ID, HALL_ID, seats));

        // Verifica el rollback del primer asiento
        verify(redisTemplate, times(1)).delete(contains("A:1"));
    }

    @Test
    void getSeatStatusByFunction_ReturnsCombinedStatus() {
        Ticket dbTicket = Ticket.builder().rowLetter("A").seatNumber(1).build();
        when(ticketRepository.findByFunctionId(FUNCTION_ID)).thenReturn(List.of(dbTicket));
        when(redisTemplate.keys("seat:lock:" + FUNCTION_ID + ":*"))
                .thenReturn(Set.of("seat:lock:" + FUNCTION_ID + ":B:2"));

        List<SeatStatusResponse> result = seatLockService.getSeatStatusByFunction(FUNCTION_ID);

        assertEquals(2, result.size());
        assertTrue(
                result.stream().anyMatch(s -> s.rowLetter().equals("A") && s.status() == SeatDisplayStatus.COMPRADO));
        assertTrue(
                result.stream().anyMatch(s -> s.rowLetter().equals("B") && s.status() == SeatDisplayStatus.BLOQUEADO));
    }

    @Test
    void getSeatSummaryByFunction_ReturnsCorrectSummary() {
        when(ticketRepository.countByFunctionId(FUNCTION_ID)).thenReturn(5L);
        when(redisTemplate.keys("seat:lock:" + FUNCTION_ID + ":*"))
                .thenReturn(Set.of("seat:lock:" + FUNCTION_ID + ":B:2", "seat:lock:" + FUNCTION_ID + ":B:3"));

        SeatSummaryResponse summary = seatLockService.getSeatSummaryByFunction(FUNCTION_ID);

        assertEquals(7L, summary.total());
        assertEquals(2L, summary.bloqueados());
        assertEquals(5L, summary.comprados());
    }

    @Test
    void isSeatLockedByUser_LockedByUser_ReturnsTrue() {
        String redisKey = "seat:lock:" + FUNCTION_ID + ":A:1";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(redisKey)).thenReturn(String.valueOf(USER_ID));

        boolean locked = seatLockService.isSeatLockedByUser(FUNCTION_ID, "A", 1, USER_ID);

        assertTrue(locked);
    }

    @Test
    void isSeatLockedByUser_LockedByOtherUser_ReturnsFalse() {
        String redisKey = "seat:lock:" + FUNCTION_ID + ":A:1";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(redisKey)).thenReturn("999"); // other user ID

        boolean locked = seatLockService.isSeatLockedByUser(FUNCTION_ID, "A", 1, USER_ID);

        assertFalse(locked);
    }

    @Test
    void isSeatLockedByUser_NotLocked_ReturnsFalse() {
        String redisKey = "seat:lock:" + FUNCTION_ID + ":A:1";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(redisKey)).thenReturn(null);

        boolean locked = seatLockService.isSeatLockedByUser(FUNCTION_ID, "A", 1, USER_ID);

        assertFalse(locked);
    }

    @Test
    void releaseSeats_DeletesFromRedis() {
        List<SeatRequest> seats = List.of(new SeatRequest("A", 1), new SeatRequest("B", 2));

        assertDoesNotThrow(() -> seatLockService.releaseSeats(FUNCTION_ID, seats));

        verify(redisTemplate).delete("seat:lock:" + FUNCTION_ID + ":A:1");
        verify(redisTemplate).delete("seat:lock:" + FUNCTION_ID + ":B:2");
    }

    @Test
    void getSeatSummaryByFunction_ActiveKeysNull_ReturnsCorrectSummary() {
        when(ticketRepository.countByFunctionId(FUNCTION_ID)).thenReturn(5L);
        when(redisTemplate.keys("seat:lock:" + FUNCTION_ID + ":*")).thenReturn(null);

        SeatSummaryResponse summary = seatLockService.getSeatSummaryByFunction(FUNCTION_ID);

        assertEquals(5L, summary.total());
        assertEquals(0L, summary.bloqueados());
        assertEquals(5L, summary.comprados());
    }

    @Test
    void getSeatStatusByFunction_ActiveKeysNull_ReturnsOnlyPurchased() {
        Ticket dbTicket = Ticket.builder().rowLetter("A").seatNumber(1).build();
        when(ticketRepository.findByFunctionId(FUNCTION_ID)).thenReturn(List.of(dbTicket));
        when(redisTemplate.keys("seat:lock:" + FUNCTION_ID + ":*")).thenReturn(null);

        List<SeatStatusResponse> result = seatLockService.getSeatStatusByFunction(FUNCTION_ID);

        assertEquals(1, result.size());
        assertEquals("A", result.get(0).rowLetter());
        assertEquals(1, result.get(0).seatNumber());
        assertEquals(SeatDisplayStatus.COMPRADO, result.get(0).status());
    }

    @Test
    void getSeatStatusByFunction_InvalidKeysFormat_IgnoresInvalidKeys() {
        Ticket dbTicket = Ticket.builder().rowLetter("A").seatNumber(1).build();
        when(ticketRepository.findByFunctionId(FUNCTION_ID)).thenReturn(List.of(dbTicket));
        // keys with invalid part counts (4 and 6 parts instead of 5)
        when(redisTemplate.keys("seat:lock:" + FUNCTION_ID + ":*"))
                .thenReturn(Set.of(
                        "seat:lock:" + FUNCTION_ID + ":B:2", // valid
                        "seat:lock:" + FUNCTION_ID + ":B", // 4 parts
                        "seat:lock:" + FUNCTION_ID + ":B:2:extra" // 6 parts
                ));

        List<SeatStatusResponse> result = seatLockService.getSeatStatusByFunction(FUNCTION_ID);

        // only the valid and purchased ones should be in the list
        assertEquals(2, result.size());
        assertTrue(
                result.stream().anyMatch(s -> s.rowLetter().equals("A") && s.status() == SeatDisplayStatus.COMPRADO));
        assertTrue(result.stream().anyMatch(
                s -> s.rowLetter().equals("B") && s.seatNumber() == 2 && s.status() == SeatDisplayStatus.BLOQUEADO));
    }
}