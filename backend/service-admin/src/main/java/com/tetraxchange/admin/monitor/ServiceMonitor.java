package com.tetraxchange.admin.monitor;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.time.Instant;
import java.util.List;

@Service
public class ServiceMonitor {
    private static final List<String> SERVICES = List.of("service-identity", "service-user",
            "service-product", "service-order", "service-trading", "service-delivery",
            "service-review", "service-moderation", "service-notification");
    private final DiscoveryClient discovery;
    private final RestClient http = RestClient.builder().build();

    public ServiceMonitor(DiscoveryClient discovery) { this.discovery = discovery; }

    public List<ServiceHealth> snapshot() {
        return SERVICES.stream().map(this::check).toList();
    }

    private ServiceHealth check(String name) {
        List<ServiceInstance> instances;
        try { instances = discovery.getInstances(name); }
        catch (Exception ex) {
            return new ServiceHealth(name, 0, 0, "DISCOVERY_UNAVAILABLE", Instant.now(),
                    "Nacos lookup failed; application health not established.");
        }
        int healthy = 0;
        for (ServiceInstance instance : instances) {
            try {
                String healthUrl = instance.getUri().toString() + "/actuator/health";
                var response = http.get().uri(healthUrl).retrieve().toEntity(String.class);
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null
                        && response.getBody().contains("\"status\":\"UP\"")) healthy++;
            } catch (Exception ignored) { /* A failed probe is not a healthy instance. */ }
        }
        String status = instances.isEmpty() ? "NOT_REGISTERED"
                : healthy == instances.size() ? "AVAILABLE"
                : healthy == 0 ? "REGISTERED_UNHEALTHY" : "PARTIALLY_AVAILABLE";
        return new ServiceHealth(name, instances.size(), healthy, status, Instant.now(),
                "Registered count comes from Nacos; healthy count requires an HTTP /actuator/health probe. Other services may not expose this endpoint.");
    }
}