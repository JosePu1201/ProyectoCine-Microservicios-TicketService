-- =========================================
-- V3__create_invoice_detail_table.sql
-- =========================================

CREATE TABLE invoice_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    ticket_id BIGINT NOT NULL,

    invoice_id BIGINT NOT NULL,

    total DECIMAL(10,2) NOT NULL,

    CONSTRAINT uk_invoice_ticket
        UNIQUE (
            ticket_id,
            invoice_id
        ),

    CONSTRAINT fk_invoice_detail_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES ticket(id),

    CONSTRAINT fk_invoice_detail_invoice
        FOREIGN KEY (invoice_id)
        REFERENCES invoice(id)
);