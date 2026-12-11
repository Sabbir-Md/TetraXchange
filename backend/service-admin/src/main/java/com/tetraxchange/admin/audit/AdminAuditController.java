package com.tetraxchange.admin.audit;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/admin/AuditLogs")
public class AdminAuditController {
    private final AdminAuditService audit;
    public AdminAuditController(AdminAuditService audit) { this.audit = audit; }

    @GetMapping
    public List<AdminAuditRecord> list(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal Jwt jwt) {
        if (page < 1 || size < 1 || size > 100 || page > 100000)
            throw new IllegalArgumentException("Invalid pagination parameters");
        return audit.list(page, size);
    }
}