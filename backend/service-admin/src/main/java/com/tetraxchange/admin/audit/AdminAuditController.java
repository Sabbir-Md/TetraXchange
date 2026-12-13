
package com.tetraxchange.admin.audit;

import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.common.Result;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"", "/admin"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminAuditController {

    private final AdminAuditService auditService;

    public AdminAuditController(
            AdminAuditService auditService
    ) {
        this.auditService = auditService;
    }

    // ========================================
    // Legacy Audit Log Endpoint
    // ========================================

    @GetMapping("/AuditLogs")
    public List<AdminAuditRecord> legacyLogs(

            @RequestParam(defaultValue = "1")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {

        return auditService.list(page, size);
    }

    // ========================================
    // Paginated Audit Log Endpoint
    // ========================================

    @GetMapping("/audit-logs")
    public Result<PageResponse<AdminAuditRecord>> findAll(

            @RequestParam(defaultValue = "1")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {

        return Result.success(
                auditService.findAll(page, size)
        );
    }
}
