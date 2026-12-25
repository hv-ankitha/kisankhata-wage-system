CREATE TABLE pay_cycles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    cycle_type VARCHAR(20) NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    closed_by BIGINT,
    closed_at DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_pay_cycles_name (name),
    KEY idx_pay_cycles_status_period (status, period_start, period_end),
    CONSTRAINT fk_pay_cycles_created_by FOREIGN KEY (created_by) REFERENCES user_accounts (id),
    CONSTRAINT fk_pay_cycles_closed_by FOREIGN KEY (closed_by) REFERENCES user_accounts (id)
);

ALTER TABLE workers
    ADD COLUMN village VARCHAR(120),
    ADD COLUMN joining_date DATE,
    ADD COLUMN default_pay_type VARCHAR(20) NOT NULL DEFAULT 'DAILY',
    ADD COLUMN default_rate DECIMAL(12, 2) NOT NULL DEFAULT 0.00;

UPDATE workers SET joining_date = DATE(created_at) WHERE joining_date IS NULL;

ALTER TABLE farm_jobs
    ADD COLUMN pay_type VARCHAR(20) NOT NULL DEFAULT 'DAILY',
    ADD COLUMN rate_per_unit DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    ADD COLUMN hazardous BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN hazard_allowance DECIMAL(12, 2) NOT NULL DEFAULT 0.00;

ALTER TABLE work_logs
    ADD COLUMN deduction_reason VARCHAR(200);

ALTER TABLE worker_advances
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
    ADD COLUMN requested_by BIGINT,
    ADD COLUMN decided_by BIGINT,
    ADD COLUMN decision_note VARCHAR(500),
    ADD COLUMN decided_at DATETIME(6),
    ADD CONSTRAINT fk_advances_requested_by FOREIGN KEY (requested_by) REFERENCES user_accounts (id),
    ADD CONSTRAINT fk_advances_decided_by FOREIGN KEY (decided_by) REFERENCES user_accounts (id);

ALTER TABLE payouts
    ADD COLUMN cycle_id BIGINT,
    ADD COLUMN payment_mode VARCHAR(20) NOT NULL DEFAULT 'CASH',
    ADD COLUMN receipt_code VARCHAR(40);

UPDATE payouts SET receipt_code = CONCAT('KK-', LPAD(id, 12, '0')) WHERE receipt_code IS NULL;

ALTER TABLE payouts
    MODIFY COLUMN receipt_code VARCHAR(40) NOT NULL,
    ADD UNIQUE KEY uk_payouts_receipt_code (receipt_code),
    ADD CONSTRAINT fk_payouts_cycle FOREIGN KEY (cycle_id) REFERENCES pay_cycles (id);
