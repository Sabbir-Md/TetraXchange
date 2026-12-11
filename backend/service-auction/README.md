# TetraXchange Auction Service

Java 17 / Spring Boot 3.0.2, MyBatis-Plus, MySQL 8, Redis, Nacos and STOMP over WebSocket.

## Database setup

Execute `db/migration/V1__auction_core.sql` against the database configured by `AUCTION_DB_URL` before starting the service. This is a **manual SQL migration**; there is no Flyway runner in this Maven module. Provision the schema and users separately. Do not run on a production database without reviewing existing tables.

## Configuration

Required values include `DB_PASSWORD` and `JWT_PUBLIC_KEY_PATH`. Start Nacos on port 8848 (or configure `NACOS_SERVER_ADDR`), MySQL and Redis. The HTTP service defaults to port 8086. Set `AUCTION_WEB_ORIGIN` to the exact front-end origin and `AUCTION_ZONE` to the desired business-time zone.

## Auction workflow

- A scheduled job plans daily auctions. An eligible in-stock product is selected at or after the randomly selected start time.
- Joining requires a valid JWT, a resolved user profile, an open entry window and an available seat. The seller cannot join.
- When capacity is reached (5–10 participants), bidding begins; otherwise the entry window closes after two minutes and requires at least five participants to begin.
- Bid messages are sent to `/app/auctions/{id}/bid` over STOMP and must include `requestId` (UUID) and `amount`. User-specific acknowledgement and error queues are `/user/queue/auction-ack` and `/user/queue/auction-errors`.
- Auction state updates are broadcast after commit to `/topic/auctions/{id}`. Read current status from `GET /auctions/today` and `GET /auctions/{id}`; join with `POST /auctions/{id}/join`.

## Winner checkout

Apply service-order/db/migration/V3__auction_checkout.sql after the auction V1 migration. All three services must use the same MySQL schema and InnoDB tables. This implementation deliberately uses the repository's existing shared database for atomic checkout, not a distributed saga.

The winner submits POST /orders/auction/{id}/checkout with a saved addressId and their normal JWT. The order service verifies address ownership, locks the auction, decrements stock, creates the COD order at the winning price and completes settlement in one transaction. Retrying returns the existing order ID. Failed transactions roll back. The auction UI polls for the completed status. No background settlement worker is needed for this approach.

Limitations: no automatic expiration of unclaimed wins, no stock hold before checkout, and no automatic stock restoration on order cancellation. Separate databases require a different settlement architecture.

## Tests

From `backend/` run `mvn -pl service-auction -am test`. Integration tests with real MySQL, Redis, Nacos and an identity token are still required before production use.
