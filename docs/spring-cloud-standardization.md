# Spring Cloud standardization

All 14 business services and gateway retain Nacos discovery and now have Actuator and opt-in Nacos Config via legacy bootstrap (existing 2022.0.0.0-RC2 Alibaba BOM). Enable with NACOS_CONFIG_ENABLED=true and publish `<spring.application.name>.yaml` in the configured namespace/group. Keep secrets in environment variables. Refresh is disabled intentionally. Existing local configuration remains the default.

Product and Search use Feign with LoadBalancer by default, with optional USER_BASE_URL / PRODUCT_BASE_URL overrides. Admin has explicit LoadBalancer dependency; its discovery-based health monitor intentionally uses instance addresses. AI external HTTP calls remain unchanged. User, Identity and Media have no confirmed need for Feign.

Sentinel starter is added to servlet business services; production flow rules, dashboard, persistent rule sources, Feign fallback policy and reactive gateway Sentinel integration are not configured. No arbitrary traffic limits are imposed. Redis remains in Auction; other caches require a concrete consistency/expiry design.

Before merging, run `mvn -f backend/pom.xml clean verify` with Java 17 and verify Nacos registration, Feign calls, health endpoint access controls, Sentinel compatibility and optional config loading. No build or runtime test has been executed by this change. Review existing security configurations before exposing any Actuator endpoint; keep service ports private. Admin JWT defaults differ from gateway defaults and require integration configuration.
