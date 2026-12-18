CREATE TABLE accounts (
    id BIGINT AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    balance DECIMAL(15,0) NOT NULL,
    PRIMARY KEY(id)
);