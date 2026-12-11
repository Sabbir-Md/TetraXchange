package com.tetraxchange.admin.audit;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AdminAuditService {
    private final JdbcTemplate jdbc;
    public AdminAuditService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public void record(long adminId, String action, String service, String targetType,
                       String targetId, String description, String result) {
        jdbc.update("""
            INSERT INTO admin_audit_log
            (administrator_identity_id, action_type, target_service, target_type,
             target_id, action_description, result)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """, adminId, action, service, targetType, targetId, description, result);
    }

    public List<AdminAuditRecord> list(int page, int size) {
        int offset = (page - 1) * size;
        return jdbc.query("""
            SELECT id, administrator_identity_id, administrator_user_id, action_type,
                   target_service, target_type, target_id, action_description, result, created_at
            FROM admin_audit_log ORDER BY created_at DESC LIMIT ? OFFSET ?
            """, (rs, n) -> new AdminAuditRecord(rs.getLong("id"),
                rs.getLong("administrator_identity_id"),
                (Long) rs.getObject("administrator_user_id"),
                rs.getString("action_type"), rs.getString("target_service"),
                rs.getString("target_type"), rs.getString("target_id"),
                rs.getString("action_description"), rs.getString("result"),
                rs.getTimestamp("created_at").toInstant()), size, offset);
    }
}