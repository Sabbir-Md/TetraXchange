CREATE TABLE IF NOT EXISTS admin_audit_log (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  administrator_identity_id BIGINT NOT NULL,
  administrator_user_id BIGINT NULL,
  action_type VARCHAR(80) NOT NULL,
  target_service VARCHAR(80) NOT NULL,
  target_type VARCHAR(80) NOT NULL,
  target_id VARCHAR(128) NULL,
  action_description VARCHAR(500) NOT NULL,
  result VARCHAR(30) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_admin_audit_created (created_at),
  INDEX idx_admin_audit_actor (administrator_identity_id)
);