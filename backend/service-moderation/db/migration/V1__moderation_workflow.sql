CREATE TABLE IF NOT EXISTS moderation_report (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 reporter_id BIGINT NOT NULL,
 target_type VARCHAR(24) NOT NULL,
 target_id BIGINT NOT NULL,
 category VARCHAR(40) NOT NULL,
 description VARCHAR(3000) NOT NULL,
 evidence_reference VARCHAR(500) NULL,
 status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
 assigned_admin_id BIGINT NULL,
 resolution VARCHAR(1000) NULL,
 admin_notes VARCHAR(3000) NULL,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 KEY idx_mod_reporter (reporter_id,created_at),
 KEY idx_mod_queue (status,created_at),
 KEY idx_mod_target (target_type,target_id,status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS moderation_action (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 report_id BIGINT NOT NULL,
 admin_id BIGINT NOT NULL,
 action_type VARCHAR(40) NOT NULL,
 details VARCHAR(3000) NULL,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 KEY idx_mod_action_report (report_id,created_at),
 CONSTRAINT fk_mod_action_report FOREIGN KEY (report_id) REFERENCES moderation_report(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;