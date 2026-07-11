
CREATE TABLE ticket (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    user_id BIGINT NOT NULL,
    cinema_id BIGINT NOT NULL,
    hall_id BIGINT NOT NULL,
    function_id BIGINT NOT NULL,

    position_x INT NOT NULL,
    position_y INT NOT NULL,

    purchase_date TIMESTAMP NULL,

   status ENUM(
        'COMPRADO',
        'USADO'
    ) NOT NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uk_ticket_function_position
        UNIQUE (
            function_id,
            position_x,
            position_y
        )
);