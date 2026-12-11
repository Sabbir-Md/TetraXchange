# Notification Service integration contract

Service: `service-notification`, port 8075.

## Trusted event ingestion

`POST /notifications/internal/events` accepts JSON fields `recipientUserId`, `type`, `title`, `message`, optional `referenceType`/`referenceId`, and required stable `eventId`. Allowed types: ACCOUNT_ACTIVITY, ORDER_CREATED, ORDER_STATUS_CHANGED, ORDER_CANCELLED, DELIVERY_UPDATE, TRADING_REQUEST, TRADING_ACCEPTED, TRADING_REJECTED, TRADING_COMPLETED, CHAT_MESSAGE, REVIEW_ACTIVITY, MODERATION_DECISION, SYSTEM_ANNOUNCEMENT.

The route is deliberately not protected by an end-user JWT: a BUYER/SELLER token does not prove service origin. It requires `X-Internal-Service-Key` matching `NOTIFICATION_INTERNAL_SHARED_SECRET`. Until the team leader provisions and distributes a secret through deployment secrets, keep this endpoint unavailable (unset secret returns 503). Do not use a forwarded user JWT as service authentication. Production recommendation: replace shared secret with workload identity/mTLS and rotate credentials.

The eventId must be stable across retries; uniqueness is per recipient and event. Producers must not put credentials or sensitive personal data in messages. Orders, Trading, Delivery, Chat, Review and Moderation should call this contract only after their event is committed (prefer outbox/retry delivery).

## Recipient API

All GET/read/delete operations derive recipient ID from JWT subject and never accept a recipient ID from the caller. JWT verification uses the same RS256 public-key, issuer and audience conventions as Product/AI. Admin announcements require ADMIN. User Service profile resolution is not required for in-app delivery; the current User API has no suitable bulk-recipient contract for announcement fan-out. The announcement endpoint currently accepts explicit recipient IDs from an administrator; a future User Service directory/broadcast API should own audience selection.

## Database

Apply `db/migration/V1__notification_events.sql` to the service database before rollout. It creates the persistent table and recipient/event uniqueness plus retrieval indexes.
