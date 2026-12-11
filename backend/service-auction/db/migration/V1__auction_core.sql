-- MySQL 8.0+; execute once against the AUCTION_DB_URL schema before starting service-auction.
-- Use InnoDB so auction row locks serialize joining, bidding and settlement transitions.
CREATE TABLE IF NOT EXISTS auctions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    auction_date DATE NOT NULL,
    starts_at DATETIME(6) NOT NULL,
    entry_closes_at DATETIME(6) NULL,
    ends_at DATETIME(6) NULL,
    product_id BIGINT NULL,
    seller_id BIGINT NULL,
    starting_price DECIMAL(12,2) NULL,
    capacity INT NOT NULL,
    joined_count INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    highest_bid_id BIGINT NULL,
    highest_amount DECIMAL(12,2) NULL,
    winner_user_id BIGINT NULL,
    revision BIGINT NOT NULL DEFAULT 0,
    UNIQUE KEY uq_auction_date (auction_date),
    KEY idx_auction_transition (status, entry_closes_at, ends_at),
    CONSTRAINT chk_auction_capacity CHECK (capacity BETWEEN 5 AND 10),
    CONSTRAINT chk_auction_joined CHECK (joined_count >= 0 AND joined_count <= capacity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS auction_participants (
    auction_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    joined_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (auction_id, user_id),
    CONSTRAINT fk_auction_participant FOREIGN KEY (auction_id)
        REFERENCES auctions (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS bids (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    auction_id BIGINT NOT NULL,
    bidder_id BIGINT NOT NULL,
    request_id VARCHAR(36) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_bid_request (auction_id, bidder_id, request_id),
    KEY idx_bid_auction (auction_id, id),
    CONSTRAINT fk_bid_participant FOREIGN KEY (auction_id, bidder_id)
        REFERENCES auction_participants (auction_id, user_id),
    CONSTRAINT chk_bid_positive CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS auction_settlements (
    auction_id BIGINT NOT NULL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    winner_user_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    step VARCHAR(20) NOT NULL DEFAULT 'RESERVE',
    order_id VARCHAR(128) NULL,
    next_attempt_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    lease_token VARCHAR(36) NULL,
    lease_until DATETIME(6) NULL,
    KEY idx_settlement_ready (step, next_attempt_at, lease_until),
    CONSTRAINT fk_settlement_auction FOREIGN KEY (auction_id)
        REFERENCES auctions (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
