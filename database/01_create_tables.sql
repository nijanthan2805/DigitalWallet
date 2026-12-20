CREATE DATABASE IF NOT EXISTS digital_wallet_db;
USE digital_wallet_db;

CREATE TABLE IF NOT EXISTS users (
 user_id INT AUTO_INCREMENT PRIMARY KEY,
 full_name VARCHAR(100) NOT NULL,
 email VARCHAR(120) NOT NULL UNIQUE,
 phone VARCHAR(20) NOT NULL UNIQUE,
 kyc_level VARCHAR(20) NOT NULL DEFAULT 'BASIC',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS wallets (
 wallet_id INT AUTO_INCREMENT PRIMARY KEY,
 user_id INT NOT NULL UNIQUE,
 balance DECIMAL(14,2) NOT NULL DEFAULT 0.00,
 status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_wallet_user FOREIGN KEY(user_id) REFERENCES users(user_id),
 CONSTRAINT chk_wallet_balance CHECK(balance >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS merchants (
 merchant_id INT AUTO_INCREMENT PRIMARY KEY,
 merchant_name VARCHAR(100) NOT NULL,
 category VARCHAR(60) NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS beneficiaries (
 beneficiary_id INT AUTO_INCREMENT PRIMARY KEY,
 display_name VARCHAR(100) NOT NULL,
 wallet_id INT NOT NULL,
 CONSTRAINT fk_beneficiary_wallet FOREIGN KEY(wallet_id) REFERENCES wallets(wallet_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_beneficiaries (
 user_id INT NOT NULL,
 beneficiary_id INT NOT NULL,
 PRIMARY KEY(user_id, beneficiary_id),
 FOREIGN KEY(user_id) REFERENCES users(user_id),
 FOREIGN KEY(beneficiary_id) REFERENCES beneficiaries(beneficiary_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
 transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 reference_no VARCHAR(40) NOT NULL UNIQUE,
 transaction_type VARCHAR(30) NOT NULL,
 sender_wallet_id INT NULL,
 receiver_wallet_id INT NULL,
 merchant_id INT NULL,
 amount DECIMAL(14,2) NOT NULL,
 status VARCHAR(20) NOT NULL,
 description VARCHAR(255),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(sender_wallet_id) REFERENCES wallets(wallet_id),
 FOREIGN KEY(receiver_wallet_id) REFERENCES wallets(wallet_id),
 FOREIGN KEY(merchant_id) REFERENCES merchants(merchant_id),
 CHECK(amount > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ledger_entries (
 ledger_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 transaction_id BIGINT NOT NULL,
 wallet_id INT NOT NULL,
 entry_type VARCHAR(10) NOT NULL,
 amount DECIMAL(14,2) NOT NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(transaction_id) REFERENCES transactions(transaction_id),
 FOREIGN KEY(wallet_id) REFERENCES wallets(wallet_id),
 CHECK(amount > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fraud_alerts (
 alert_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 transaction_id BIGINT NOT NULL,
 user_id INT NOT NULL,
 reason VARCHAR(255) NOT NULL,
 alert_status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(transaction_id) REFERENCES transactions(transaction_id),
 FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

CREATE INDEX idx_tx_created ON transactions(created_at);
CREATE INDEX idx_tx_sender ON transactions(sender_wallet_id, created_at);
CREATE INDEX idx_alert_status ON fraud_alerts(alert_status);
