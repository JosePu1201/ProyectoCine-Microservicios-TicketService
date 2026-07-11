package com.ticket.service.demo.repository;

import com.ticket.service.demo.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("SELECT DISTINCT i FROM Invoice i LEFT JOIN FETCH i.details d LEFT JOIN FETCH d.ticket WHERE i.userId = :userId")
    List<Invoice> findByUserId(@Param("userId") Long userId);

    @Query("SELECT i FROM Invoice i LEFT JOIN FETCH i.details d LEFT JOIN FETCH d.ticket WHERE i.id = :id")
    Optional<Invoice> findByIdWithDetailsAndTickets(@Param("id") Long id);
}
