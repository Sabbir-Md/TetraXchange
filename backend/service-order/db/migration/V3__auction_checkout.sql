-- Requires auction V1 migration and the existing shared tetraxchange database.
ALTER TABLE orders ADD COLUMN auction_id BIGINT NULL, ADD UNIQUE KEY uq_order_auction (auction_id);
