# Moderation decisions

Buyers and sellers can find **My Reports** under Account. Existing reports use the identity JWT subject as reporter ID; the moderation service maps that to a profile ID through an authenticated internal User Service endpoint before sending a notification. It never assumes account IDs and profile IDs are equal.

Admins can resolve or dismiss a report, supply a public resolution and private notes, and explicitly select no enforcement, warning (user, product or review), account suspension (user), or listing restriction (product). The action derives its target from the report itself. Activity reports support no enforcement. A closed report cannot be reopened or assigned. Dismissal cannot apply enforcement.

A reporter is notified on resolution or dismissal. The affected profile receives a separate notice only for an explicit enforcement action. No reporter identity, public report reference or internal notes are included in the affected-user notification. A suspended user cannot access the marketplace while suspended; their notice remains stored.

## Configuration

Set the **same nonempty** `NOTIFICATION_INTERNAL_SHARED_SECRET` environment variable in service-moderation and service-notification. Restart both services. Use an existing configured secret if present; do not commit it. The service queues notifications in the existing moderation_action table in the same transaction as the decision, and retries with stable event IDs. No database migration is necessary. If the secret is absent, queued notices wait until it is configured. Admin history shows pending or delivered, not raw notification payloads.

The existing identity/product endpoints are idempotent. They run before the report transaction commits; a downstream failure leaves the report under review. The database and remote service are not one distributed transaction, so a network/commit interruption after an enforcement succeeds may require an administrator to retry. Repeated suspension/restriction is safe.

If using Nacos external gateway configuration, ensure `/api/moderation/**` and `/api/notifications/**` route to the respective services with StripPrefix=1, preserving the controller prefix. Do not expose internal routes through the gateway.

## Manual acceptance checklist

1. Sign in as a buyer or seller, report a user or listing and open Account > My Reports. Verify Pending.
2. As admin, start review. Verify the same report changes to Under review.
3. Resolve with public resolution, private notes and No enforcement. Verify only the reporter sees the resolution and receives a notification; private notes remain admin-only.
4. Dismiss another report with a reason. Verify the reporter sees Dismissed and receives a notification; no target notice.
5. Resolve a user report with Warning and verify the affected user receives a separate notice with no reporter identity.
6. Resolve a product report with Restrict listing; verify the affected seller notice and listing status in Product Management. Restore a test listing as needed.
7. On a test account, resolve a user report with Suspend account; verify status in User Management. Reactivate the test account to check its notification.
8. Stop Notification Service, resolve a report, check pending history, restart it and confirm one notification is delivered. Check that a different user cannot read the report.
9. Verify previously resolved reports remain visible in My Reports. Notifications are only generated for new decisions after this update; no retroactive bulk notices are sent.
