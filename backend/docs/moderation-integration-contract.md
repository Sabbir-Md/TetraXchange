# Moderation Service integration contract

Service: `service-moderation`, port 8074. Apply `db/migration/V1__moderation_workflow.sql` before rollout.

## Target verification and dependencies
The service resolves targets through Feign/LoadBalancer service names: `service-user` (`GET /user/Find/{id}`), `service-product` (`GET /product/Find/{id}`), and `service-review` (`GET /reviews/Find/{id}`). Verification failure is fail-closed: the report is not accepted if the dependency is unavailable. Configure *_SERVICE_URL only for local fixed URLs; leave unset for Nacos discovery.

## AI advisory
Admin-only `POST /moderation/Admin/{id}/Analyze` calls existing AI `/ai/ModerateContent` or `/ai/DetectScam` using the authenticated administrator's bearer token because AI currently accepts only user JWTs. This is delegated user-context authentication, not service identity. AI output is advisory and never triggers enforcement. If AI is unavailable, manual review continues. Do not add a second OpenRouter integration.

## Explicit integration blockers for team lead
* Chat reporting is intentionally not enabled until Chat publishes a stable read/verification API and a content reference contract. Do not accept arbitrary chat IDs as verified evidence.
* Product, User and Review currently expose public read/lookup endpoints, but no authorized moderation enforcement endpoints. To support actual removal/suspension, each owning service must provide ADMIN-authorized, audited, idempotent moderation commands (e.g. hide/restore product, suspend/restore account, hide/restore review), with actor ID, reason, and moderation report ID. This service does not write into their databases.
* Notification event delivery can be wired after the team leader provisions the protected internal Notification Service authentication secret/contract. No untrusted user JWT is forwarded as proof of service origin.
* Admin assignment accepts the ID in the request only as a selected assignee; production should verify that ID belongs to an active ADMIN via an authoritative admin directory endpoint. The actor performing assignment/decision always comes from the JWT subject.
