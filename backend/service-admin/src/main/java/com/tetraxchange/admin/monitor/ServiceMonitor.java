package com.tetraxchange.admin.monitor;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;
import java.util.List;

@Service
public class ServiceMonitor {

    private static final List<String> SERVICES = List.of(
            "api-gateway",
            "service-identity",
            "service-user",
            "service-product",
            "service-order",
            "service-auction",
            "service-trading",
            "service-review",
            "service-search",
            "service-ai",
            "service-media",
            "service-chat",
            "service-moderation",
            "service-notification",
            "service-admin"
    );

    private enum ProbeStatus {
        UP,
        DOWN,
        PROTECTED,
        UNREACHABLE,
        UNKNOWN
    }

    private final DiscoveryClient discovery;
    private final RestTemplate http;

    public ServiceMonitor(DiscoveryClient discovery) {
        this.discovery = discovery;

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(1500);
        factory.setReadTimeout(2000);

        this.http = new RestTemplate(factory);
    }

    public List<ServiceHealth> snapshot() {
        return SERVICES.parallelStream()
                .map(this::check)
                .toList();
    }

    private ServiceHealth check(String name) {

        List<ServiceInstance> instances;

        try {
            instances = discovery.getInstances(name);
        } catch (Exception exception) {
            return new ServiceHealth(
                    name,
                    0,
                    0,
                    "DISCOVERY_UNAVAILABLE",
                    Instant.now(),
                    "Nacos lookup failed."
            );
        }

        if (instances == null || instances.isEmpty()) {
            return new ServiceHealth(
                    name,
                    0,
                    0,
                    "NOT_REGISTERED",
                    Instant.now(),
                    "No discoverable service instances."
            );
        }

        int healthy = 0;
        int unhealthy = 0;
        int protectedCount = 0;
        int unreachable = 0;
        int unknown = 0;

        for (ServiceInstance instance : instances) {

            switch (probe(instance)) {
                case UP -> healthy++;
                case DOWN -> unhealthy++;
                case PROTECTED -> protectedCount++;
                case UNREACHABLE -> unreachable++;
                case UNKNOWN -> unknown++;
            }
        }

        String status;
        String description;

        if (healthy == instances.size()) {

            status = "AVAILABLE";
            description = "All instances passed health checks.";

        } else if (healthy > 0) {

            status = "PARTIALLY_AVAILABLE";
            description = healthy + " of " + instances.size()
                    + " instances passed health checks.";

        } else if (unhealthy == instances.size()) {

            status = "REGISTERED_UNHEALTHY";
            description = "All instances reported unhealthy status.";

        } else if (protectedCount == instances.size()) {

            status = "HEALTH_PROTECTED";
            description = "Service registered; health endpoint "
                    + "requires authorization.";

        } else if (unreachable == instances.size()) {

            status = "UNREACHABLE";
            description = "Registered instances could not be reached.";

        } else {

            status = "HEALTH_UNKNOWN";
            description = "Application health could not be confirmed.";
        }

        description += " UP: " + healthy
                + ", DOWN: " + unhealthy
                + ", Protected: " + protectedCount
                + ", Unreachable: " + unreachable
                + ", Unknown: " + unknown + ".";

        return new ServiceHealth(
                name,
                instances.size(),
                healthy,
                status,
                Instant.now(),
                description
        );
    }

    private ProbeStatus probe(ServiceInstance instance) {

        try {
            String healthUrl =
                    instance.getUri().toString()
                            .replaceAll("/+$", "")
                            + "/actuator/health";

            var response = http.getForEntity(
                    healthUrl,
                    JsonNode.class
            );

            JsonNode body = response.getBody();

            if (body == null) {
                return ProbeStatus.UNKNOWN;
            }

            String status = body.path("status").asText();

            return switch (status) {
                case "UP" -> ProbeStatus.UP;
                case "DOWN", "OUT_OF_SERVICE" -> ProbeStatus.DOWN;
                default -> ProbeStatus.UNKNOWN;
            };

        } catch (HttpStatusCodeException exception) {

            int code = exception.getStatusCode().value();

            if (code == 401 || code == 403) {
                return ProbeStatus.PROTECTED;
            }

            if (code == 503) {
                try {
                    JsonNode body = new com.fasterxml.jackson.databind
                            .ObjectMapper()
                            .readTree(exception.getResponseBodyAsString());

                    String status = body.path("status").asText();

                    if ("DOWN".equals(status)
                            || "OUT_OF_SERVICE".equals(status)) {
                        return ProbeStatus.DOWN;
                    }
                } catch (Exception ignored) {
                    // Health status could not be established.
                }
            }

            return ProbeStatus.UNKNOWN;

        } catch (ResourceAccessException exception) {

            return ProbeStatus.UNREACHABLE;

        } catch (Exception exception) {

            return ProbeStatus.UNKNOWN;
        }
    }
}