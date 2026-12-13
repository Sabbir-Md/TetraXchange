
package com.tetraxchange.admin.api;

import com.tetraxchange.admin.audit.AdminAuditService;
import com.tetraxchange.admin.client.OrderAdminClient;
import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.admin.service.AdminIdentityService;
import com.tetraxchange.admin.service.DownstreamResponseService;
import com.tetraxchange.common.Result;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Statement;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/disputes", "/admin/disputes"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminDisputeController {

    private final JdbcTemplate jdbc;
    private final AdminAuditService audit;
    private final AdminIdentityService identity;
    private final OrderAdminClient orders;
    private final DownstreamResponseService responses;

    public AdminDisputeController(
            JdbcTemplate jdbc,
            AdminAuditService audit,
            AdminIdentityService identity,
            OrderAdminClient orders,
            DownstreamResponseService responses
    ) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.identity = identity;
        this.orders = orders;
        this.responses = responses;
    }

    public record CreateRequest(
            @NotNull @Positive Long orderId,
            @NotBlank @Size(max = 200) String subject,
            @NotBlank @Size(max = 2000) String description
    ) {}

    public record ResolveRequest(
            @NotBlank @Size(max = 2000) String resolution
    ) {}

    @GetMapping
    public Result<PageResponse<Map<String, Object>>> findAll(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {
            throw badRequest("Invalid pagination");
        }

        if (status != null && status.isBlank()) {
            status = null;
        }

        if (status != null
                && !List.of(
                "OPEN",
                "UNDER_REVIEW",
                "RESOLVED"
        ).contains(status)) {
            throw badRequest("Invalid dispute status");
        }

        long offset = (long) (page - 1) * size;

        List<Map<String, Object>> items =
                jdbc.queryForList("""
                    SELECT * FROM admin_dispute
                    WHERE (? IS NULL OR status = ?)
                    ORDER BY id DESC
                    LIMIT ? OFFSET ?
                    """,
                        status, status, size, offset
                );

        Long total = jdbc.queryForObject("""
                SELECT COUNT(*) FROM admin_dispute
                WHERE (? IS NULL OR status = ?)
                """,
                Long.class,
                status, status
        );

        return Result.success(
                new PageResponse<>(
                        items, page, size,
                        total == null ? 0 : total
                )
        );
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> findById(
            @PathVariable Long id
    ) {
        return Result.success(requireDispute(id));
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {

        return Result.success(
                Map.of(
                        "totalDisputes", count(null),
                        "openDisputes", count("OPEN"),
                        "underReview", count("UNDER_REVIEW"),
                        "resolvedDisputes", count("RESOLVED")
                )
        );
    }

    @PostMapping
    @Transactional
    public Result<Map<String, Object>> create(
            @Valid @RequestBody CreateRequest request
    ) {

        responses.requireSuccess(
                orders.findById(request.orderId()),
                "service-order"
        );

        long adminId = identity.getAdminId();

        KeyHolder key = new GeneratedKeyHolder();

        jdbc.update(connection -> {

            var statement = connection.prepareStatement("""
                    INSERT INTO admin_dispute
                    (order_id, subject, description,
                     status, assigned_admin_id)
                    VALUES (?, ?, ?, 'OPEN', ?)
                    """,
                    Statement.RETURN_GENERATED_KEYS
            );

            statement.setLong(1, request.orderId());
            statement.setString(2, request.subject().strip());
            statement.setString(3, request.description().strip());
            statement.setLong(4, adminId);

            return statement;

        }, key);

        if (key.getKey() == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to create dispute"
            );
        }

        long id = key.getKey().longValue();

        audit.record(
                "DISPUTE_CREATE",
                "service-admin",
                "DISPUTE",
                String.valueOf(id),
                request.subject(),
                "SUCCESS"
        );

        return Result.success(requireDispute(id));
    }

    @PutMapping("/{id}/review")
    @Transactional
    public Result<Map<String, Object>> review(
            @PathVariable Long id
    ) {

        requireDispute(id);

        int updated = jdbc.update("""
                UPDATE admin_dispute
                SET status = 'UNDER_REVIEW',
                    assigned_admin_id = ?
                WHERE id = ? AND status = 'OPEN'
                """,
                identity.getAdminId(), id
        );

        if (updated != 1) {
            throw conflict();
        }

        audit.record(
                "DISPUTE_REVIEW",
                "service-admin",
                "DISPUTE",
                id.toString(),
                "Dispute under review",
                "SUCCESS"
        );

        return Result.success(requireDispute(id));
    }

    @PutMapping("/{id}/resolve")
    @Transactional
    public Result<Map<String, Object>> resolve(
            @PathVariable Long id,
            @Valid @RequestBody ResolveRequest request
    ) {

        requireDispute(id);

        int updated = jdbc.update("""
                UPDATE admin_dispute
                SET status = 'RESOLVED',
                    resolution = ?,
                    assigned_admin_id = ?
                WHERE id = ?
                  AND status = 'UNDER_REVIEW'
                """,
                request.resolution().strip(),
                identity.getAdminId(),
                id
        );

        if (updated != 1) {
            throw conflict();
        }

        audit.record(
                "DISPUTE_RESOLVE",
                "service-admin",
                "DISPUTE",
                id.toString(),
                request.resolution(),
                "SUCCESS"
        );

        return Result.success(requireDispute(id));
    }

    private Map<String, Object> requireDispute(Long id) {

        if (id == null || id <= 0) {
            throw badRequest("Invalid dispute ID");
        }

        var rows = jdbc.queryForList(
                "SELECT * FROM admin_dispute WHERE id = ?",
                id
        );

        if (rows.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Dispute not found"
            );
        }

        return rows.get(0);
    }

    private long count(String status) {

        Long total = jdbc.queryForObject("""
                SELECT COUNT(*) FROM admin_dispute
                WHERE (? IS NULL OR status = ?)
                """,
                Long.class,
                status, status
        );

        return total == null ? 0 : total;
    }

    private ResponseStatusException badRequest(
            String message
    ) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, message
        );
    }

    private ResponseStatusException conflict() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Invalid dispute status transition"
        );
    }
}
