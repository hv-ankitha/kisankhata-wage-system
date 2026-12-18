CREATE TABLE IF NOT EXISTS farms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    location VARCHAR(200),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS farm_fields (
    id BIGINT NOT NULL AUTO_INCREMENT,
    farm_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    area_acres DECIMAL(10, 3) NOT NULL,
    crop_name VARCHAR(120),
    PRIMARY KEY (id),
    UNIQUE KEY uk_farm_fields_farm_name (farm_id, name),
    CONSTRAINT fk_farm_fields_farm FOREIGN KEY (farm_id) REFERENCES farms (id)
);

CREATE TABLE IF NOT EXISTS farm_jobs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    farm_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_farm_jobs_farm_name (farm_id, name),
    CONSTRAINT fk_farm_jobs_farm FOREIGN KEY (farm_id) REFERENCES farms (id)
);

CREATE TABLE IF NOT EXISTS farm_budgets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    farm_id BIGINT NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    allocated_amount DECIMAL(12, 2) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_farm_budget_period (farm_id, period_start, period_end),
    CONSTRAINT fk_farm_budgets_farm FOREIGN KEY (farm_id) REFERENCES farms (id)
);

CREATE TABLE IF NOT EXISTS workers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_workers_phone (phone)
);

CREATE TABLE IF NOT EXISTS work_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    worker_id BIGINT NOT NULL,
    work_date DATE NOT NULL,
    pay_type VARCHAR(20) NOT NULL,
    quantity DECIMAL(12, 3) NOT NULL,
    rate_per_unit DECIMAL(12, 2) NOT NULL,
    overtime_hours DECIMAL(8, 2) NOT NULL,
    overtime_rate DECIMAL(12, 2) NOT NULL,
    allowance DECIMAL(12, 2) NOT NULL,
    deduction DECIMAL(12, 2) NOT NULL,
    gross_pay DECIMAL(12, 2) NOT NULL,
    overtime_pay DECIMAL(12, 2) NOT NULL,
    net_pay DECIMAL(12, 2) NOT NULL,
    notes VARCHAR(500),
    PRIMARY KEY (id),
    KEY idx_work_logs_worker_date (worker_id, work_date),
    CONSTRAINT fk_work_logs_worker FOREIGN KEY (worker_id) REFERENCES workers (id)
);

CREATE TABLE IF NOT EXISTS work_log_fields (
    work_log_id BIGINT NOT NULL,
    field_id BIGINT NOT NULL,
    PRIMARY KEY (work_log_id),
    KEY idx_work_log_fields_field (field_id),
    CONSTRAINT fk_work_log_fields_log FOREIGN KEY (work_log_id) REFERENCES work_logs (id),
    CONSTRAINT fk_work_log_fields_field FOREIGN KEY (field_id) REFERENCES farm_fields (id)
);

CREATE TABLE IF NOT EXISTS work_log_jobs (
    work_log_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    PRIMARY KEY (work_log_id),
    KEY idx_work_log_jobs_job (job_id),
    CONSTRAINT fk_work_log_jobs_log FOREIGN KEY (work_log_id) REFERENCES work_logs (id),
    CONSTRAINT fk_work_log_jobs_job FOREIGN KEY (job_id) REFERENCES farm_jobs (id)
);

CREATE TABLE IF NOT EXISTS worker_advances (
    id BIGINT NOT NULL AUTO_INCREMENT,
    worker_id BIGINT NOT NULL,
    granted_date DATE NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    outstanding_balance DECIMAL(12, 2) NOT NULL,
    notes VARCHAR(500),
    PRIMARY KEY (id),
    KEY idx_advances_worker_date (worker_id, granted_date),
    CONSTRAINT fk_advances_worker FOREIGN KEY (worker_id) REFERENCES workers (id)
);

CREATE TABLE IF NOT EXISTS worker_notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    worker_id BIGINT NOT NULL,
    title VARCHAR(120) NOT NULL,
    message VARCHAR(500) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    read_at DATETIME(6),
    PRIMARY KEY (id),
    KEY idx_notifications_worker_created (worker_id, created_at),
    CONSTRAINT fk_notifications_worker FOREIGN KEY (worker_id) REFERENCES workers (id)
);

CREATE TABLE IF NOT EXISTS user_accounts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(60) NOT NULL,
    password_hash VARCHAR(200) NOT NULL,
    role VARCHAR(20) NOT NULL,
    owner_slot VARCHAR(20),
    worker_id BIGINT,
    active BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_accounts_username (username),
    UNIQUE KEY uk_user_accounts_owner_slot (owner_slot),
    UNIQUE KEY uk_user_accounts_worker (worker_id),
    CONSTRAINT fk_user_accounts_worker FOREIGN KEY (worker_id) REFERENCES workers (id)
);

CREATE TABLE IF NOT EXISTS login_sessions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash CHAR(64) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_login_sessions_token_hash (token_hash),
    KEY idx_login_sessions_user_expiry (user_id, expires_at),
    CONSTRAINT fk_login_sessions_user FOREIGN KEY (user_id) REFERENCES user_accounts (id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_user_id BIGINT,
    actor_username VARCHAR(60),
    actor_role VARCHAR(20),
    http_method VARCHAR(10) NOT NULL,
    request_path VARCHAR(500) NOT NULL,
    response_status INT NOT NULL,
    occurred_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_audit_logs_occurred_at (occurred_at),
    KEY idx_audit_logs_actor_time (actor_user_id, occurred_at)
);

ALTER TABLE audit_logs MODIFY COLUMN response_status INT NOT NULL;

CREATE TABLE IF NOT EXISTS payouts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    worker_id BIGINT NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    paid_date DATE NOT NULL,
    gross_pay DECIMAL(12, 2) NOT NULL,
    work_log_deductions DECIMAL(12, 2) NOT NULL,
    net_wages DECIMAL(12, 2) NOT NULL,
    advance_recovery DECIMAL(12, 2) NOT NULL,
    net_paid DECIMAL(12, 2) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_payouts_worker_paid_date (worker_id, paid_date),
    CONSTRAINT fk_payouts_worker FOREIGN KEY (worker_id) REFERENCES workers (id)
);

CREATE TABLE IF NOT EXISTS payout_work_logs (
    payout_id BIGINT NOT NULL,
    work_log_id BIGINT NOT NULL,
    PRIMARY KEY (payout_id, work_log_id),
    UNIQUE KEY uk_payout_work_log (work_log_id),
    CONSTRAINT fk_payout_work_logs_payout FOREIGN KEY (payout_id) REFERENCES payouts (id),
    CONSTRAINT fk_payout_work_logs_work_log FOREIGN KEY (work_log_id) REFERENCES work_logs (id)
);
