# TetraXchange API Gateway

Port: 8090 (GATEWAY_PORT). Java 17. Set JWT_PUBLIC_KEY_PATH to the identity service public key; configure NACOS_SERVER_ADDR and FRONTEND_ORIGIN as needed.

Routes use `/api/<service>/<original-service-path>` and remove the first two segments. Example: `/api/notification/notifications/MyNotifications`. Explicit routes target all fourteen service names through Nacos and Spring Cloud LoadBalancer. The admin registration name still needs confirmation.

The gateway validates supplied bearer tokens; downstream services remain responsible for authentication requirements and role authorization. Internal service credentials are stripped. Do not expose backend service ports publicly. Internal routes and downstream authorization require integration verification before deployment.

From backend: `mvn -pl api-gateway -am package -DskipTests`, then `java -jar api-gateway/target/api-gateway-1.0-SNAPSHOT.jar`. Health: `/actuator/health`.

Build and runtime integration have not yet been verified. Sentinel rate limiting is not included in this initial implementation.
