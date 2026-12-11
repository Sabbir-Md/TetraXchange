package com.tetraxchange.admin.api;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class IntegrationStatusController {
    @GetMapping("/IntegrationStatus")
    public Map<String, Object> status() {
        return Map.of("implemented", List.of("service health via Nacos and best-effort actuator probe",
                        "administration-owned audit log"),
                "blocked", List.of("account administration", "product administration",
                        "order and delivery monitoring", "trading and review monitoring",
                        "moderation operations", "complete dashboard statistics"),
                "note", "See docs/admin-integration-contracts.md. No unsupported downstream endpoints are called.");
    }
}