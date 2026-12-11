CREATE TABLE IF NOT EXISTS order_tracking_event (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 order_id BIGINT NOT NULL,
 status VARCHAR(32) NOT NULL,
 recorded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 INDEX idx_tracking_order (order_id,id)
);
