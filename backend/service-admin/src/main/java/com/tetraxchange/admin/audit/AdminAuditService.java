
package com.tetraxchange.admin.audit;

import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.admin.service.AdminIdentityService;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminAuditService {

    private final JdbcTemplate jdbc;

    private final AdminIdentityService identityService;

    public AdminAuditService(
            JdbcTemplate jdbc,
            AdminIdentityService identityService
    ) {
        this.jdbc = jdbc;
        this.identityService = identityService;
    }

    // ========================================
    // Record Authenticated Administrator Action
    // ========================================

    public void record(
            String action,
            String service,
            String targetType,
            String targetId,
            String description,
            String result
    ) {

        long adminId = identityService.getAdminId();

        record(
                adminId,
                action,
                service,
                targetType,
                targetId,
                description,
                result
        );
    }

    // ========================================
    // Persist Audit Record
    // ========================================

    public void record(
            long adminId,
            String action,
            String service,
            String targetType,
            String targetId,
            String description,
            String result
    ) {

        if (adminId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid administrator ID"
            );
        }

        if (action == null || action.isBlank()
                || service == null || service.isBlank()
                || targetType == null || targetType.isBlank()
                || description == null || description.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid audit record"
            );
        }

        if (!"SUCCESS".equals(result)
                && !"FAILURE".equals(result)
                && !"PENDING".equals(result)) {

            throw new IllegalArgumentException(
                    "Invalid audit result"
            );
        }

        jdbc.update("""
                INSERT INTO admin_audit_log
                (
                    administrator_identity_id,
                    action_type,
                    target_service,
                    target_type,
                    target_id,
                    action_description,
                    result
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                adminId,
                limit(action, 80),
                limit(service, 80),
                limit(targetType, 80),
                limit(targetId, 128),
                limit(description, 500),
                result
        );
    }

    // ========================================
    // Retrieve Audit Logs
    // ========================================

    public List<AdminAuditRecord> list(
            int page,
            int size
    ) {

        validatePagination(page, size);

        long offset = (long) (page - 1) * size;

        return jdbc.query("""
                SELECT
                    id,
                    administrator_identity_id,
                    administrator_user_id,
                    action_type,
                    target_service,
                    target_type,
                    target_id,
                    action_description,
                    result,
                    created_at
                FROM admin_audit_log
                ORDER BY created_at DESC, id DESC
                LIMIT ? OFFSET ?
                """,
                (rs, rowNum) -> new AdminAuditRecord(
                        rs.getLong("id"),
                        rs.getLong("administrator_identity_id"),
                        rs.getObject(
                                "administrator_user_id",
                                Long.class
                        ),
                        rs.getString("action_type"),
                        rs.getString("target_service"),
                        rs.getString("target_type"),
                        rs.getString("target_id"),
                        rs.getString("action_description"),
                        rs.getString("result"),
                        rs.getTimestamp("created_at").toInstant()
                ),
                size,
                offset
        );
    }

    // ========================================
    // Paginated Audit Logs
    // ========================================

    public PageResponse<AdminAuditRecord> findAll(
            int page,
            int size
    ) {

        validatePagination(page, size);

        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM admin_audit_log",
                Long.class
        );

        return new PageResponse<>(
                list(page, size),
                page,
                size,
                total == null ? 0L : total
        );
    }

    // ========================================
    // Pagination Validation
    // ========================================

    private void validatePagination(
            int page,
            int size
    ) {

        if (page < 1 || page > 100000
                || size < 1 || size > 100) {

            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }
    }

    private String limit(String value, int maxLength) {

        if (value == null) {
            return null;
        }

        return value.length() <= maxLength
                ? value
                : value.substring(0, maxLength);
    }
}
