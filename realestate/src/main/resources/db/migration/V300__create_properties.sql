CREATE TABLE properties(
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    build_year INT NOT NULL,
    city VARCHAR(10) NOT NULL,
    district VARCHAR(10) NOT NULL,
    ping DECIMAL(7,2) NOT NULL,
    down_payment DECIMAL(15,0) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_properties_user_id (user_id),
    PRIMARY KEY(id)
);