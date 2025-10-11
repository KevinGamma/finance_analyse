CREATE DATABASE IF NOT EXISTS finance_analyse CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE finance_analyse;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_username (username)
);

CREATE TABLE IF NOT EXISTS stock_analyse (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_code VARCHAR(64) NOT NULL,
    analysis_type VARCHAR(32) NOT NULL DEFAULT 'COMPREHENSIVE',
    raw_response TEXT NOT NULL,
    requested_at TIMESTAMP NOT NULL,
    INDEX idx_stock_analyse_requested_at (requested_at)
);

CREATE TABLE IF NOT EXISTS news_analyse (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    keyword VARCHAR(128) NOT NULL,
    raw_response TEXT NOT NULL,
    requested_at TIMESTAMP NOT NULL,
    INDEX idx_news_analyse_requested_at (requested_at)
);
CREATE TABLE IF NOT EXISTS decision_support_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company_code VARCHAR(64) NOT NULL,
    decision_mode VARCHAR(32) NOT NULL,
    scenario_key VARCHAR(64) NOT NULL,
    decision_input TEXT NOT NULL,
    response_payload LONGTEXT NOT NULL,
    evaluated_at TIMESTAMP NOT NULL,
    INDEX idx_decision_support_history_user_created_at (user_id, evaluated_at),
    CONSTRAINT fk_decision_support_history_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS paper_trade_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    cash_balance DECIMAL(19,4) NOT NULL,
    realized_pnl DECIMAL(19,4) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_paper_trade_account_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS paper_positions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    symbol VARCHAR(32) NOT NULL,
    quantity BIGINT NOT NULL,
    average_cost DECIMAL(19,4) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_paper_positions_user_symbol (user_id, symbol),
    CONSTRAINT fk_paper_positions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS paper_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    symbol VARCHAR(32) NOT NULL,
    side VARCHAR(8) NOT NULL,
    quantity BIGINT NOT NULL,
    executed_price DECIMAL(19,4) NOT NULL,
    executed_value DECIMAL(19,4) NOT NULL,
    status VARCHAR(16) NOT NULL,
    executed_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_paper_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_paper_orders_user_executed_at (user_id, executed_at)
);
