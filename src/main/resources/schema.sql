CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

CREATE TABLE IF NOT EXISTS accounts (
    id             BIGINT       AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20)  NOT NULL UNIQUE,
    owner_name     VARCHAR(100) NOT NULL,
    account_type   ENUM('SAVINGS','CURRENT') NOT NULL,
    balance        DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    pin            VARCHAR(10)  NOT NULL,
    is_frozen      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    id             BIGINT       AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20)  NOT NULL,
    type           ENUM('DEPOSIT','WITHDRAWAL','TRANSFER_IN','TRANSFER_OUT') NOT NULL,
    amount         DECIMAL(15,2) NOT NULL,
    balance_after  DECIMAL(15,2) NOT NULL,
    description    VARCHAR(255),
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_txn_account
        FOREIGN KEY (account_number) REFERENCES accounts(account_number)
        ON DELETE CASCADE
);
