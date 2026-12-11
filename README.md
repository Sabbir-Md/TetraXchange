# TetraXchange – AI-powered second-hand goods marketplace

Team Tetraverse · Spring Cloud microservices · Vue 3 frontend

## 1. Architecture

```
            Vue 3 frontend (buyer / seller / admin / AI assistant)
                              |
                  Spring Cloud Gateway  :8080
              (routing · auth · rate limit · lb://)
                              |
        +---------------------+----------------------+
        |   Nacos :8848  (service discovery + config) |
        +----+---------------+---------------+--------+---------------+
             |               |               |                        |
     identity-service  marketplace-service  trading-service   engagement-service
         :8101             :8102              :8103               :8104
       identity_db      marketplace_db       trading_db         engagement_db
             \_______________ RabbitMQ (async events) _______________/
```

| Module | Port | Owner | Responsibility | Database |
|---|---|---|---|---|
| gateway | 8080 | all | routing, JWT check, CORS, load balancing | – |
| identity-service | 8101 | Shaon Debnath | register, login, JWT, profiles, roles | identity_db |
| marketplace-service | 8102 | Islam Sahedul | products, categories, images, search, listings | marketplace_db |
| trading-service | 8103 | Ahamed Foysal | offers, negotiation, orders, reviews, disputes | trading_db |
| engagement-service | 8104 | Md Mahamudul Hasan Sabbir | AI agents, messaging, notifications, moderation | engagement_db |
| common | – | all | shared `ApiResponse` wrapper | – |

## 2. Design rules
- **Data isolation:** each service owns its database. Cross-service references are plain ids
  (e.g. `Product.sellerId` = identity user id), never foreign keys.
- **Sync calls:** OpenFeign by service name (`@FeignClient("marketplace-service")`), resolved by Nacos and
  load-balanced by Spring Cloud LoadBalancer.
- **Async events (RabbitMQ):** `order.created` → marketplace marks product RESERVED; `order.completed` → SOLD;
  `offer.received` / `message.sent` → engagement creates notifications.
- **Auth:** identity-service issues JWT; gateway validates it and forwards `X-User-Id` / `X-User-Role` headers.
- **Responses:** every endpoint returns `ApiResponse<T>`.

## 3. Run it
```bash
docker compose up -d                 # MySQL + Nacos + RabbitMQ
mvn clean install -DskipTests        # build all modules
# start each *Application class (IDEA) or:  mvn -pl identity-service spring-boot:run
```
Nacos console: http://localhost:8848/nacos – all 5 services should appear under *Service Management*.

## 4. Load-balancing demo (Nacos task)
Start two marketplace instances (IDEA: duplicate run config, add env `SERVER_PORT=8112`), then:
```bash
for i in 1 2 3 4; do curl http://localhost:8080/api/marketplace-service/instance; done
# port alternates 8102 / 8112 (gateway lb://)
for i in 1 2 3 4; do curl http://localhost:8080/api/trading-service/call-marketplace; done
# Feign + Nacos + LoadBalancer from trading-service
```

## 5. Marketplace API (implemented)
| Method | Path | Notes |
|---|---|---|
| GET | /api/products | `keyword, categoryId, condition, minPrice, maxPrice, sort, page, size` |
| GET | /api/products/{id} | detail |
| GET | /api/products/seller/{sellerId} | seller listings |
| POST | /api/products | header `X-User-Id` |
| PUT | /api/products/{id} | owner only |
| DELETE | /api/products/{id} | soft delete (REMOVED) |
| PUT | /api/products/{id}/status | internal, used by trading-service |
| GET/POST | /api/categories | list / create |

## 6. Next steps
1. identity-service: user entity, BCrypt, JWT issue; gateway JWT filter
2. marketplace: image upload, seed categories
3. trading-service: offers/orders + RabbitMQ events
4. engagement-service: Spring AI agents, chat, notifications
5. Vue 3 frontend (`frontend/`)
