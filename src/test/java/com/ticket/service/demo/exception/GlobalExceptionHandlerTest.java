package com.ticket.service.demo.exception;

import static org.hamcrest.Matchers.hasKey;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.ticket.service.demo.config.SecurityConfig;

/**
 * Tests para GlobalExceptionHandler que verifica:
 * - Todos los códigos HTTP de respuesta
 * - Estructura consistente de error (timestamp, status, error, message)
 * - Manejo de excepciones de negocio personalizadas
 */
@WebMvcTest(ExceptionTestController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String SEAT_PURCHASED_MSG = "El asiento ya ha sido comprado";
    private static final String SEAT_LOCKED_MSG = "El asiento está bloqueado por otro usuario";
    private static final String INVALID_LOCK_MSG = "El bloqueo no es válido o ha expirado";
    private static final String SERVICE_ERROR_MSG = "Error interno del servicio";

    // ─── Tests: SeatAlreadyPurchasedException (409 CONFLICT) ──────────────────

    @Test
    void handleSeatAlreadyPurchased_ShouldReturnConflict() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/test/seat-already-purchased")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Asiento Ya Comprado"))
                .andExpect(jsonPath("$.message").value(SEAT_PURCHASED_MSG))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    // ─── Tests: SeatAlreadyLockedException (409 CONFLICT) ──────────────────

    @Test
    void handleSeatAlreadyLocked_ShouldReturnConflict() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/test/seat-already-locked")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Asiento Ya Bloqueado"))
                .andExpect(jsonPath("$.message").value(SEAT_LOCKED_MSG))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    // ─── Tests: InvalidSeatLockException (400 BAD_REQUEST) ──────────────────

    @Test
    void handleInvalidSeatLock_ShouldReturnBadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/test/invalid-seat-lock")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bloqueo Inválido o Expirado"))
                .andExpect(jsonPath("$.message").value(INVALID_LOCK_MSG))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    // ─── Tests: ServiceException (500 INTERNAL_SERVER_ERROR) ────────────────

    @Test
    void handleServiceException_ShouldReturnInternalServerError() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/test/service-exception")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Error de Servicio"))
                .andExpect(jsonPath("$.message").value(SERVICE_ERROR_MSG))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    // ─── Tests: Response Structure Validation ───────────────────────────────

    @Test
    void errorResponse_ShouldContainAllRequiredFields() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/test/seat-already-purchased")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasKey("timestamp")))
                .andExpect(jsonPath("$", hasKey("status")))
                .andExpect(jsonPath("$", hasKey("error")))
                .andExpect(jsonPath("$", hasKey("message")))
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").isNumber())
                .andExpect(jsonPath("$.error").isString())
                .andExpect(jsonPath("$.message").isString());
    }

    // ─── Tests: Conflict vs BadRequest Status Codes ──────────────────────────

    @Test
    void lockExceptions_ShouldReturnConflict_Not_BadRequest() throws Exception {
        // Arrange: Test both lock exceptions
        
        // Act & Assert: SeatAlreadyLocked
        mockMvc.perform(get("/test/seat-already-locked")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Act & Assert: SeatAlreadyPurchased
        mockMvc.perform(get("/test/seat-already-purchased")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void lockValidationException_ShouldReturnBadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/test/invalid-seat-lock")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ─── Tests: Message Persistence ──────────────────────────────────────────

    @Test
    void exceptionMessage_ShouldBePropagatedInResponse() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/test/seat-already-purchased")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(SEAT_PURCHASED_MSG));

        mockMvc.perform(get("/test/seat-already-locked")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(SEAT_LOCKED_MSG));

        mockMvc.perform(get("/test/invalid-seat-lock")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(INVALID_LOCK_MSG));
    }

    // ─── Tests: MethodArgumentNotValidException (400 BAD_REQUEST) ───────────

    @Test
    void handleValidationErrors_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Error de Validación"))
                .andExpect(jsonPath("$.message").value("name: Name cannot be blank"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    // ─── Test Controller for Exception Throwing ───────────────────────────────

    // Esta clase se define como una clase separada más abajo en el archivo
}

@org.springframework.web.bind.annotation.RestController
class ExceptionTestController {
    private static final String SEAT_PURCHASED_MSG = "El asiento ya ha sido comprado";
    private static final String SEAT_LOCKED_MSG = "El asiento está bloqueado por otro usuario";
    private static final String INVALID_LOCK_MSG = "El bloqueo no es válido o ha expirado";
    private static final String SERVICE_ERROR_MSG = "Error interno del servicio";

    @org.springframework.web.bind.annotation.GetMapping("/test/seat-already-purchased")
    public void throwSeatAlreadyPurchased() {
        throw new SeatAlreadyPurchasedException(SEAT_PURCHASED_MSG);
    }

    @org.springframework.web.bind.annotation.GetMapping("/test/seat-already-locked")
    public void throwSeatAlreadyLocked() {
        throw new SeatAlreadyLockedException(SEAT_LOCKED_MSG);
    }

    @org.springframework.web.bind.annotation.GetMapping("/test/invalid-seat-lock")
    public void throwInvalidSeatLock() {
        throw new InvalidSeatLockException(INVALID_LOCK_MSG);
    }

    @org.springframework.web.bind.annotation.GetMapping("/test/service-exception")
    public void throwServiceException() {
        throw new ServiceException(SERVICE_ERROR_MSG);
    }

    @org.springframework.web.bind.annotation.PostMapping("/test/validation")
    public void throwValidation(@jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody ValidationTestDto dto) {
        // No-op
    }
}

class ValidationTestDto {
    @jakarta.validation.constraints.NotBlank(message = "Name cannot be blank")
    private String name;

    public ValidationTestDto() {}

    public ValidationTestDto(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
