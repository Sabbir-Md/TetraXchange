package com.tetraxchange.auction.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface AuctionHistoryMapper {

    @Select("""
        SELECT
            a.id,
            a.product_id AS productId,
            a.auction_date AS auctionDate,
            a.status,
            a.capacity,
            a.joined_count AS joinedCount,
            a.starting_price AS startingPrice,
            a.highest_amount AS highestAmount,
            a.starts_at AS startsAt,
            a.ends_at AS endsAt
        FROM auctions a
        WHERE a.status IN (
            'SETTLING', 'COMPLETED', 'FINISHED', 'CANCELLED'
        )
        ORDER BY a.id DESC
        LIMIT #{size} OFFSET #{offset}
        """)
    List<Map<String, Object>> history(
            @Param("size") int size,
            @Param("offset") long offset
    );

    @Select("""
        SELECT COUNT(*)
        FROM auctions
        WHERE status IN (
            'SETTLING', 'COMPLETED', 'FINISHED', 'CANCELLED'
        )
        """)
    long historyCount();

    @Select("""
        SELECT
            a.id,
            a.product_id AS productId,
            a.auction_date AS auctionDate,
            a.status,
            a.capacity,
            a.joined_count AS joinedCount,
            a.starting_price AS startingPrice,
            a.highest_amount AS highestAmount,
            a.starts_at AS startsAt,
            a.ends_at AS endsAt,

            CASE
                WHEN a.status = 'CANCELLED'
                    THEN 'CANCELLED'

                WHEN a.status IN (
                    'SCHEDULED', 'JOINING', 'BIDDING'
                )
                    THEN 'ACTIVE'

                WHEN a.winner_user_id = #{userId}
                    THEN 'WON'

                WHEN a.winner_user_id IS NULL
                    THEN 'NO_WINNER'

                ELSE 'LOST'
            END AS result,

            CASE
                WHEN a.status = 'SETTLING'
                    AND a.winner_user_id = #{userId}
                    THEN 1
                ELSE 0
            END AS pendingCheckout,

            (
                SELECT MAX(b.amount)
                FROM bids b
                WHERE b.auction_id = a.id
                    AND b.bidder_id = #{userId}
            ) AS myHighestBid,

            (
                SELECT COUNT(*)
                FROM bids b
                WHERE b.auction_id = a.id
                    AND b.bidder_id = #{userId}
            ) AS myBidCount

        FROM auctions a

        INNER JOIN auction_participants p
            ON p.auction_id = a.id

        WHERE p.user_id = #{userId}

        AND (
            #{filter} = 'ALL'

            OR (
                #{filter} = 'WON'
                AND a.winner_user_id = #{userId}
                AND a.status IN (
                    'SETTLING', 'COMPLETED', 'FINISHED'
                )
            )

            OR (
                #{filter} = 'LOST'
                AND a.winner_user_id IS NOT NULL
                AND a.winner_user_id <> #{userId}
                AND a.status IN (
                    'SETTLING', 'COMPLETED', 'FINISHED'
                )
            )

            OR (
                #{filter} = 'PENDING'
                AND a.winner_user_id = #{userId}
                AND a.status = 'SETTLING'
            )
        )

        ORDER BY
            CASE
                WHEN a.status = 'SETTLING'
                    AND a.winner_user_id = #{userId}
                THEN 0
                ELSE 1
            END,
            a.id DESC

        LIMIT #{size} OFFSET #{offset}
        """)
    List<Map<String, Object>> myAuctions(
            @Param("userId") long userId,
            @Param("filter") String filter,
            @Param("size") int size,
            @Param("offset") long offset
    );

    @Select("""
        SELECT COUNT(*)
        FROM auctions a
        INNER JOIN auction_participants p
            ON p.auction_id = a.id
        WHERE p.user_id = #{userId}
        AND (
            #{filter} = 'ALL'
            OR (
                #{filter} = 'WON'
                AND a.winner_user_id = #{userId}
                AND a.status IN (
                    'SETTLING', 'COMPLETED', 'FINISHED'
                )
            )
            OR (
                #{filter} = 'LOST'
                AND a.winner_user_id IS NOT NULL
                AND a.winner_user_id <> #{userId}
                AND a.status IN (
                    'SETTLING', 'COMPLETED', 'FINISHED'
                )
            )
            OR (
                #{filter} = 'PENDING'
                AND a.winner_user_id = #{userId}
                AND a.status = 'SETTLING'
            )
        )
        """)
    long myAuctionCount(
            @Param("userId") long userId,
            @Param("filter") String filter
    );

    @Select("""
        SELECT
            COUNT(*) AS participated,

            COALESCE(SUM(
                CASE
                    WHEN a.winner_user_id = #{userId}
                    AND a.status IN (
                        'SETTLING', 'COMPLETED', 'FINISHED'
                    )
                    THEN 1 ELSE 0
                END
            ), 0) AS won,

            COALESCE(SUM(
                CASE
                    WHEN a.winner_user_id IS NOT NULL
                    AND a.winner_user_id <> #{userId}
                    AND a.status IN (
                        'SETTLING', 'COMPLETED', 'FINISHED'
                    )
                    THEN 1 ELSE 0
                END
            ), 0) AS lost,

            COALESCE(SUM(
                CASE
                    WHEN a.winner_user_id = #{userId}
                    AND a.status = 'SETTLING'
                    THEN 1 ELSE 0
                END
            ), 0) AS pendingCheckout

        FROM auctions a
        INNER JOIN auction_participants p
            ON p.auction_id = a.id
        WHERE p.user_id = #{userId}
        """)
    Map<String, Object> statistics(
            @Param("userId") long userId
    );

    @Select("""
        SELECT
            id,
            auction_id AS auctionId,
            amount,
            created_at AS createdAt
        FROM bids
        WHERE auction_id = #{auctionId}
            AND bidder_id = #{userId}
        ORDER BY created_at DESC, id DESC
        LIMIT #{size} OFFSET #{offset}
        """)
    List<Map<String, Object>> myBids(
            @Param("auctionId") long auctionId,
            @Param("userId") long userId,
            @Param("size") int size,
            @Param("offset") long offset
    );

    @Select("""
        SELECT COUNT(*)
        FROM bids
        WHERE auction_id = #{auctionId}
            AND bidder_id = #{userId}
        """)
    long myBidCount(
            @Param("auctionId") long auctionId,
            @Param("userId") long userId
    );
}