
package com.tetraxchange.admin.api;

import com.tetraxchange.admin.audit.AdminAuditService;
import com.tetraxchange.admin.service.AdminIdentityService;
import com.tetraxchange.common.Result;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping({"/settings", "/admin/settings"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminSettingsController {

    private static final Set<String> ALLOWED_SETTINGS =
            Set.of(
                    "platform_name",
                    "support_email",
                    "admin_notice"
            );

    private final JdbcTemplate jdbc;
    private final AdminAuditService audit;
    private final AdminIdentityService identity;

    public AdminSettingsController(
            JdbcTemplate jdbc,
            AdminAuditService audit,
            AdminIdentityService identity
    ) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.identity = identity;
    }

    public record SettingRequest(
            @NotNull
            @Size(max = 500)
            String value
    ) {}

    @GetMapping
    public Result<Map<String, String>> findAll() {

        Map<String, String> settings =
                new LinkedHashMap<>();

        jdbc.query("""
                SELECT setting_key, setting_value
                FROM admin_setting
                ORDER BY setting_key
                """,
                row -> {
                    settings.put(
                            row.getString("setting_key"),
                            row.getString("setting_value")
                    );
                }
        );

        settings.put("payment_method", "COD");

        return Result.success(settings);
    }

    @PutMapping("/{key}")
    @Transactional
    public Result<Map<String, String>> update(
            @PathVariable String key,
            @Valid @RequestBody SettingRequest request
    ) {

        if (!ALLOWED_SETTINGS.contains(key)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported or read-only setting"
            );
        }

        String value = request.value().strip();

        if ("platform_name".equals(key)
                && (value.isBlank() || value.length() > 100)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid platform name"
            );
        }

        if ("support_email".equals(key)
                && !value.isEmpty()
                && !value.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
        )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid support email"
            );
        }

        jdbc.update("""
                INSERT INTO admin_setting
                (setting_key, setting_value, updated_by)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    setting_value = VALUES(setting_value),
                    updated_by = VALUES(updated_by)
                """,
                key,
                value,
                identity.getAdminId()
        );

        audit.record(
                "SETTING_UPDATE",
                "service-admin",
                "SETTING",
                key,
                "Updated administrative setting",
                "SUCCESS"
        );

        return findAll();
    }
}
