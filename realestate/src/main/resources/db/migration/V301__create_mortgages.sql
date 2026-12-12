CREATE TABLE mortgages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    loan_amount DECIMAL(15, 0) NOT NULL,
    annual_rate DECIMAL(5, 3) NOT NULL,
    years INTEGER NOT NULL,
    start_date DATE NOT NULL,
    backfilled_periods INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE (property_id),
    FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE
);