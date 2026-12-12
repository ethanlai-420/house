CREATE TABLE mortgage_payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    mortgage_id BIGINT NOT NULL,
    period INTEGER NOT NULL,
    amount DECIMAL(15,0) NOT NULL,
    account_id BIGINT NOT NULL,
    paid_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE (mortgage_id, period),
    FOREIGN KEY (mortgage_id) REFERENCES mortgages(id) ON DELETE CASCADE
);