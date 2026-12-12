-- Apply once after auction_requests has been created and uk_auction_date removed.
ALTER TABLE auctions ADD COLUMN stock_reserved TINYINT(1) NOT NULL DEFAULT 0,
 ADD COLUMN checkout_deadline DATETIME(6) NULL,
 ADD INDEX idx_auction_checkout_deadline (status,checkout_deadline);
CREATE TABLE auction_schedule_guard (id INT NOT NULL PRIMARY KEY) ENGINE=InnoDB;
INSERT INTO auction_schedule_guard(id) VALUES(1);
UPDATE auctions SET status='CANCELLED',revision=revision+1 WHERE status='SCHEDULED' AND product_id IS NULL;
-- Existing SETTLING rows retain their legacy checkout behavior.
