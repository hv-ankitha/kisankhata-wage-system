ALTER TABLE workers
    ADD COLUMN advance_limit DECIMAL(12, 2);

ALTER TABLE work_logs
    ADD COLUMN contract_group_id VARCHAR(36);

CREATE TABLE wage_rate_floors (
    pay_type VARCHAR(20) NOT NULL,
    minimum_rate DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (pay_type)
);

INSERT INTO wage_rate_floors (pay_type, minimum_rate) VALUES
    ('DAILY', 0.00),
    ('HOURLY', 0.00),
    ('PIECE_RATE', 0.00),
    ('CONTRACT', 0.00);
