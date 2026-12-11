# Administration Service — downstream integration contracts

Status is based on repository inspection on the feature branch. The admin service must not read another service's database or infer totals from paginated responses. These are proposed contracts for the owning service teams; no downstream calls are made until approved and implemented.

All endpoints below should be internal service APIs protected by JWT validation and an explicit ADMIN authority (or a narrowly scoped service-to-service authorization policy). Preserve caller identity for audit where applicable. List endpoints must return a stable page envelope with `items`, `page`, `size`, and `totalElements`; aggregate endpoints must return database-derived exact counts and totals.

## Identity Service

| Method / endpoint | Role | Parameters / body | Expected response | Purpose | Status |
|---|---|---|---|---|---|
| GET /identity/admin/accounts | ADMIN | q, role, status, page, size | Page of safe account DTOs (id, username, email, role, active, createdAt; never password/hash) plus totalElements | List/search/filter accounts | Required; current GET /identity/Find/{id} only permits the subject's own ID |
| GET /identity/admin/accounts/{id} | ADMIN | id | Safe account DTO | Account details | Required |
| PUT /identity/admin/accounts/{id}/status | ADMIN | body: { "active": true/false, "reason": "..." } | Updated safe account DTO | Activate/suspend; preserve role and immutable audit actor | Required |
| GET /identity/admin/statistics | ADMIN | none | {total, active, inactive, buyers, sellers} | Exact account counts | Required |

## Product Service

| Method / endpoint | Role | Parameters / body | Expected response | Purpose | Status |
|---|---|---|---|---|---|
| GET /product/admin/listings | ADMIN | q, category, availability, reported, page, size | Safe product page with totalElements and moderation/report flags | Marketplace monitoring | Required; current public catalog is paginated and not an aggregate API |
| GET /product/admin/statistics | ADMIN | none | {total, available, unavailable} | Exact counts | Required |
| PUT /product/admin/listings/{id}/restriction | ADMIN | {restricted: true/false, reason: "..."} | Updated listing moderation state | Restrict/restore listings without bypassing owner rules | Required |

## Order Service

| Method / endpoint | Role | Parameters / body | Expected response | Purpose | Status |
|---|---|---|---|---|---|
| GET /orders/admin | ADMIN | status, from, to, page, size | Safe order page + totalElements | Order monitoring | Required |
| GET /orders/admin/{id} | ADMIN | id | Safe order detail incl. items, status history, COD flag and COD amount | Details / COD fulfillment | Required |
| GET /orders/admin/statistics | ADMIN | from, to | {total, byStatus, completed, cancelled, completedCodOrderValue} | Exact order metrics; COD value is fulfilled COD order value, not online payment revenue | Required |

## Delivery Service

| Method / endpoint | Role | Parameters / body | Expected response | Purpose | Status |
|---|---|---|---|---|---|
| GET /deliveries/admin | ADMIN | status, failedOnly, from, to, page, size | Safe delivery page + totalElements | Delivery monitoring | Required |
| GET /deliveries/admin/statistics | ADMIN | from, to | {total, byStatus, failed, completed} | Exact delivery activity | Required |

## Trading Service

| Method / endpoint | Role | Parameters / body | Expected response | Purpose | Status |
|---|---|---|---|---|---|
| GET /trading/admin | ADMIN | status, page, size | Trade page + totalElements | Pending/accepted/completed/cancelled/rejected trades | Required |
| GET /trading/admin/statistics | ADMIN | from, to | {total, byStatus} | Exact trading metrics | Required |

## Review Service

| Method / endpoint | Role | Parameters / body | Expected response | Purpose | Status |
|---|---|---|---|---|---|
| GET /reviews/admin | ADMIN | reported, page, size | Review page + totalElements | Review monitoring and reported reviews | Required |
| GET /reviews/admin/statistics | ADMIN | from, to | {total, reported} | Exact review activity | Required |

## Moderation Service

Coordinate these contracts with Member 2; Moderation Service remains the sole owner of report state and decision logic.

| Method / endpoint | Role | Parameters / body | Expected response | Purpose | Status |
|---|---|---|---|---|---|
| GET /moderation/admin/reports | ADMIN | status, targetType, page, size | Report page + totalElements | Pending/resolved reports | Required |
| GET /moderation/admin/reports/{id} | ADMIN | id | Report detail and evidence references with sensitive fields minimized | Review report | Required |
| GET /moderation/admin/statistics | ADMIN | from, to | {total, pending, resolved, byStatus} | Report statistics | Required |
| POST /moderation/admin/reports/{id}/decision | ADMIN | {decision, reason} | Updated report state | Moderation decision via owning service | Required |

## Service health / Nacos

| Method / endpoint | Role | Parameters / body | Expected response | Purpose | Status |
|---|---|---|---|---|---|
| GET {instance-origin}/actuator/health | Internal probe | none | Sanitized {status: UP/DOWN} | Application health distinct from Nacos registration | Optional; must be explicitly exposed by each service owner |

Do not expose `/actuator/env`, `/actuator/configprops`, `/actuator/beans`, heap dumps, or detailed health components publicly. Nacos registered-instance counts are not equivalent to application health.

## Audit and security invariants

- Admin JWT uses the existing Identity issuer, audience, RSA RS256 signature, numeric subject identity ID, expiry and `role=ADMIN`.
- The admin service derives actor identity from JWT subject; never accept actor ID or role in a request body.
- Downstream mutation APIs independently validate credentials and enforce ADMIN access; no header-only trust.
- No admin endpoint may return credential hashes, access tokens, private configuration or unnecessary personal data.
- Each mutating operation must persist success/failure audit outcome. Audit rows are append-only through this service; no edit/delete API.
- Do not aggregate page contents to claim global counts. Consume exact statistics endpoints or label the metric unavailable.
