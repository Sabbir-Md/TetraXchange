ALTER TABLE auctions ADD COLUMN cancelled_by BIGINT NULL, ADD COLUMN cancellation_reason VARCHAR(1000) NULL, ADD COLUMN cancelled_at DATETIME(6) NULL;
