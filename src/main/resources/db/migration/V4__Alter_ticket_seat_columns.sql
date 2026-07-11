ALTER TABLE ticket DROP INDEX uk_ticket_function_position;

ALTER TABLE ticket 
    CHANGE COLUMN position_x row_letter VARCHAR(2) NOT NULL,
    CHANGE COLUMN position_y seat_number INT NOT NULL;

ALTER TABLE ticket 
    ADD CONSTRAINT uk_ticket_function_seat
        UNIQUE (
            function_id,
            row_letter,
            seat_number
        );
