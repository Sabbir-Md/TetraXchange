
package com.tetraxchange.admin.api;

import com.tetraxchange.admin.audit.AdminAuditService;
import com.tetraxchange.admin.client.NotificationClient;
import com.tetraxchange.admin.service.AdminIdentityService;
import com.tetraxchange.admin.service.DownstreamResponseService;
import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.common.Result;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Statement;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({
        "/announcements",
        "/admin/announcements"
})
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnnouncementController {

    private final JdbcTemplate jdbc;
    private final NotificationClient notifications;
    private final DownstreamResponseService responses;
    private final AdminIdentityService identity;
    private final AdminAuditService audit;

    public AdminAnnouncementController(
            JdbcTemplate jdbc,
            NotificationClient notifications,
            DownstreamResponseService responses,
            AdminIdentityService identity,
            AdminAuditService audit
    ) {
        this.jdbc = jdbc;
        this.notifications = notifications;
        this.responses = responses;
        this.identity = identity;
        this.audit = audit;
    }

    public record AnnouncementRequest(

            @NotEmpty
            @Size(max = 100)
            List<@NotNull @Positive Long> recipientUserIds,

            @NotBlank
            @Size(max = 200)
            String title,

            @NotBlank
            @Size(max = 2000)
            String message

    ) {}

    @GetMapping
    public Result<PageResponse<Map<String, Object>>> findAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination"
            );
        }

        long offset = (long) (page - 1) * size;

        var items = jdbc.queryForList("""
                SELECT * FROM admin_announcement
                ORDER BY id DESC
                LIMIT ? OFFSET ?
                """,
                size, offset
        );

        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM admin_announcement",
                Long.class
        );

        return Result.success(
                new PageResponse<>(
                        items, page, size,
                        total == null ? 0 : total
                )
        );
    }

    @PostMapping
    public Result<Map<String, Object>> publish(
            @Valid @RequestBody AnnouncementRequest request
    ) {

        List<Long> recipients =
                request.recipientUserIds()
                        .stream()
                        .distinct()
                        .toList();

        long adminId = identity.getAdminId();

        KeyHolder key = new GeneratedKeyHolder();

        jdbc.update(connection -> {

            var statement = connection.prepareStatement("""
                    INSERT INTO admin_announcement
                    (title, message, recipient_count,
                     administrator_id, status)
                    VALUES (?, ?, ?, ?, 'PENDING')
                    """,
                    Statement.RETURN_GENERATED_KEYS
            );

            statement.setString(1, request.title().strip());
            statement.setString(2, request.message().strip());
            statement.setInt(3, recipients.size());
            statement.setLong(4, adminId);

            return statement;

        }, key);

        if (key.getKey() == null) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to create announcement"
            );
        }

        long id = key.getKey().longValue();

        audit.record(
                "ANNOUNCEMENT_PUBLISH",
                "service-notification",
                "ANNOUNCEMENT",
                String.valueOf(id),
                request.title(),
                "PENDING"
        );

        int delivered;

        try {

            delivered = responses.requireSuccess(
                    notifications.announce(
                            new NotificationClient.AnnouncementRequest(
                                    recipients,
                                    request.title().strip(),
                                    request.message().strip()
                            )
                    ),
                    "service-notification"
            );

            if (delivered < 0 || delivered > recipients.size()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid notification count"
                );
            }

        } catch (RuntimeException exception) {

            jdbc.update("""
                    UPDATE admin_announcement
                    SET status = 'UNCONFIRMED'
                    WHERE id = ?
                    """,
                    id
            );

            audit.record(
                    "ANNOUNCEMENT_PUBLISH",
                    "service-notification",
                    "ANNOUNCEMENT",
                    String.valueOf(id),
                    "Delivery outcome unconfirmed",
                    "PENDING"
            );

            throw exception;
        }

        String status = delivered == recipients.size()
                ? "PUBLISHED"
                : "PARTIAL";

        jdbc.update("""
                UPDATE admin_announcement
                SET status = ?, delivered_count = ?
                WHERE id = ?
                """,
                status, delivered, id
        );

        audit.record(
                "ANNOUNCEMENT_PUBLISH",
                "service-notification",
                "ANNOUNCEMENT",
                String.valueOf(id),
                "Notifications created: " + delivered,
                delivered == recipients.size()
                        ? "SUCCESS"
                        : "PENDING"
        );

        return Result.success(
                jdbc.queryForMap(
                        "SELECT * FROM admin_announcement WHERE id = ?",
                        id
                )
        );
    }
}
