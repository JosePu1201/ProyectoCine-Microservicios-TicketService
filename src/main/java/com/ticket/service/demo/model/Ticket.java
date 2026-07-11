package com.ticket.service.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.ticket.service.demo.enums.TicketStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket", uniqueConstraints = {
        @UniqueConstraint(name = "uk_ticket_function_seat", columnNames = { "function_id", "row_letter",
                "seat_number" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull
    @Column(name = "cinema_id", nullable = false)
    private Long cinemaId;

    @NotNull
    @Column(name = "hall_id", nullable = false)
    private Long hallId;

    @NotNull
    @Column(name = "function_id", nullable = false)
    private Long functionId;

    @NotNull
    @Size(max = 2)
    @Column(name = "row_letter", nullable = false, length = 2)
    private String rowLetter;

    @NotNull
    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    @Column(name = "purchase_date")
    private LocalDateTime purchaseDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "ENUM('COMPRADO', 'USADO')")
    private TicketStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
