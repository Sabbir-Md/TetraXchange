package com.tetraxchange.admin.dashboard;

import com.tetraxchange.admin.client.IdentityAdminClient;
import com.tetraxchange.admin.client.ProductAdminClient;
import com.tetraxchange.admin.client.OrderAdminClient;
import com.tetraxchange.admin.client.AuctionAdminClient;
import com.tetraxchange.admin.client.ModerationClient;
import com.tetraxchange.admin.monitor.ServiceMonitor;
import com.tetraxchange.admin.monitor.ServiceHealth;
import com.tetraxchange.admin.service.DownstreamResponseService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@RestController
@RequestMapping({"", "/admin"})
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private static final Logger log =
            LoggerFactory.getLogger(DashboardController.class);

    private final IdentityAdminClient identity;
    private final ProductAdminClient products;
    private final OrderAdminClient orders;
    private final AuctionAdminClient auctions;
    private final ModerationClient moderation;
    private final ServiceMonitor monitor;
    private final DownstreamResponseService responses;
    private final JdbcTemplate jdbc;

    public DashboardController(
            IdentityAdminClient identity,
            ProductAdminClient products,
            OrderAdminClient orders,
            AuctionAdminClient auctions,
            ModerationClient moderation,
            ServiceMonitor monitor,
            DownstreamResponseService responses,
            JdbcTemplate jdbc
    ) {
        this.identity = identity;
        this.products = products;
        this.orders = orders;
        this.auctions = auctions;
        this.moderation = moderation;
        this.monitor = monitor;
        this.responses = responses;
        this.jdbc = jdbc;
    }

    // =========================================================
    // Dashboard overview
    // =========================================================

    @GetMapping({
            "/Dashboard",
            "/dashboard/overview"
    })
    public Map<String, Object> overview() {

        Map<String, Object> dashboard =
                new LinkedHashMap<>();

        // Account statistics

        dashboard.put(
                "accounts",
                section(
                        "accounts",
                        () -> responses.requireSuccess(
                                identity.statistics(),
                                "service-identity"
                        )
                )
        );

        // Product statistics

        dashboard.put(
                "products",
                section(
                        "products",
                        () -> responses.requireSuccess(
                                products.statistics(),
                                "service-product"
                        )
                )
        );

        // Order statistics

        dashboard.put(
                "orders",
                section(
                        "orders",
                        () -> responses.requireSuccess(
                                orders.statistics(),
                                "service-order"
                        )
                )
        );

        // Auction statistics

        dashboard.put(
                "auctions",
                section(
                        "auctions",
                        () -> responses.requireSuccess(
                                auctions.statistics(),
                                "service-auction"
                        )
                )
        );

        dashboard.put("auctionRequests", section("auctionRequests",
                () -> responses.requireSuccess(auctions.requestStatistics(), "service-auction")));

        // Moderation statistics

        dashboard.put(
                "moderation",
                section(
                        "moderation",
                        () -> responses.requireSuccess(
                                moderation.summary(),
                                "service-moderation"
                        )
                )
        );

        // Dispute statistics

        dashboard.put(
                "disputes",
                section(
                        "disputes",
                        () -> Map.of(
                                "totalDisputes",
                                count("""
                                    SELECT COUNT(*)
                                    FROM admin_dispute
                                    """),

                                "openDisputes",
                                count("""
                                    SELECT COUNT(*)
                                    FROM admin_dispute
                                    WHERE status = 'OPEN'
                                    """)
                        )
                )
        );

        // Announcement statistics

        dashboard.put(
                "announcements",
                section(
                        "announcements",
                        () -> Map.of(
                                "totalAnnouncements",
                                count("""
                                    SELECT COUNT(*)
                                    FROM admin_announcement
                                    """),

                                "publishedAnnouncements",
                                count("""
                                    SELECT COUNT(*)
                                    FROM admin_announcement
                                    WHERE status = 'PUBLISHED'
                                    """)
                        )
                )
        );

        // Microservice health monitoring

        dashboard.put(
                "services",
                section(
                        "services",
                        monitor::snapshot
                )
        );

        // Statistics pending integration

        dashboard.put(
                "trading",
                unavailable(
                        "Statistics endpoint not integrated"
                )
        );

        dashboard.put(
                "reviews",
                unavailable(
                        "Statistics endpoint not integrated"
                )
        );

        dashboard.put(
                "codFulfillmentValue",
                unavailable(
                        "COD fulfillment data not integrated"
                )
        );

        // Platform configuration

        dashboard.put("paymentMethod", "COD");

        // Determine whether any dashboard section is unavailable

        boolean partial = dashboard.values()
                .stream()
                .filter(value -> value instanceof Map<?, ?>)
                .map(value -> (Map<?, ?>) value)
                .anyMatch(value ->
                        Boolean.FALSE.equals(value.get("available"))
                );

        dashboard.put("partial", partial);

        return dashboard;
    }

    // =========================================================
    // Service health endpoint
    // =========================================================

    @GetMapping({
            "/Services",
            "/system/services"
    })
    public List<ServiceHealth> services() {

        return monitor.snapshot();
    }

    // =========================================================
    // Safe dashboard section aggregation
    // =========================================================

    private Map<String, Object> section(
            String name,
            Supplier<?> supplier
    ) {
        try {

            Object data = supplier.get();

            if (data == null) {

                log.warn(
                        "Dashboard section returned null: {}",
                        name
                );

                return unavailable("No data returned");
            }

            return Map.of(
                    "available", true,
                    "data", data
            );

        } catch (RuntimeException exception) {

            log.error(
                    "Dashboard section [{}] failed",
                    name,
                    exception
            );

            return unavailable(
                    "Service or data temporarily unavailable"
            );
        }
    }

    // =========================================================
    // Unavailable section response
    // =========================================================

    private Map<String, Object> unavailable(
            String reason
    ) {
        return Map.of(
                "available", false,
                "reason", reason
        );
    }

    // =========================================================
    // Database count utility
    // =========================================================

    private long count(String sql) {

        Long total = jdbc.queryForObject(
                sql,
                Long.class
        );

        return total == null ? 0L : total;
    }
}
