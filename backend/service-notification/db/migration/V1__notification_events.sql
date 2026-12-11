CREATE TABLE IF NOT EXISTS notification (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 recipient_user_id BIGINT NOT NULL,
 type VARCHAR(40) NOT NULL,
 title VARCHAR(120) NOT NULL,
 message VARCHAR(2000) NOT NULL,
 reference_type VARCHAR(60) NULL,
 reference_id VARCHAR(128) NULL,
 event_id VARCHAR(128) NULL,
 is_read BOOLEAN NOT NULL DEFAULT FALSE,
 read_at DATETIME NULL,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 UNIQUE KEY uk_notification_recipient_event (recipient_user_id,event_id),
 KEY idx_notification_recipient_created (recipient_user_id,created_at),
 KEY idx_notification_recipient_read (recipient_user_id,is_read,created_at),
 KEY idx_notification_recipient_type (recipient_user_id,type,created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;