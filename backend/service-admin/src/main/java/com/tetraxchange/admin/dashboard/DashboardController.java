package com.tetraxchange.admin.dashboard;

import com.tetraxchange.admin.monitor.ServiceHealth;
import com.tetraxchange.admin.monitor.ServiceMonitor;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class DashboardController {
    private final ServiceMonitor monitor;
    public DashboardController(ServiceMonitor monitor) { this.monitor = monitor; }

    @GetMapping("/Dashboard")
    public Map<String, Object> dashboard() {
        Map<String, Object> sections = new LinkedHashMap<>();
        for (String key : List.of("accounts", "products", "orders", "trading",
                "deliveries", "reviews", "moderation", "codFulfillmentValue")) {
            sections.put(key, Map.of("available", false, "data", Map.of(),
                    "reason", "Required administrator statistics API is not yet available from the owning service."));
        }
        List<ServiceHealth> services = monitor.snapshot();
        sections.put("services", Map.of("available", true, "data", services));
        return Map.of("generatedAt", Instant.now(), "partial", true, "sections", sections);
    }

    @GetMapping("/Services")
    public List<ServiceHealth> services() { return monitor.snapshot(); }
}