CREATE TABLE IF NOT EXISTS cipher_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    plain_text  VARCHAR(500)  NOT NULL,
    cipher_text VARCHAR(1000) NOT NULL,
    operation   VARCHAR(10)   NOT NULL,
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);