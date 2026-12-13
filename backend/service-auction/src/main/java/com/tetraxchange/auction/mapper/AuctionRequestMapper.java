package com.tetraxchange.auction.mapper;

import com.tetraxchange.auction.entity.Auction;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface AuctionRequestMapper {

    // ==========================================
    // Notifications
    // ==========================================

    @Insert("""
        INSERT INTO notification (
            recipient_user_id,
            type,
            title,
            message,
            reference_type,
            reference_id,
            event_id,
            is_read,
            created_at
        )
        SELECT
            u.id,
            'SYSTEM_ANNOUNCEMENT',
            'Auction scheduled',
            CONCAT(
                'Auction #',
                #{id},
                ' starts at ',
                #{start},
                ' UTC'
            ),
            'AUCTION',
            CAST(#{id} AS CHAR),
            CONCAT('auction-scheduled:', #{id}),
            0,
            UTC_TIMESTAMP(6)
        FROM `user` u
        JOIN `identity` i ON i.id = u.identity_id
        WHERE i.role = 'BUYER'
          AND i.is_active = 1
        """)
    int announce(
            @Param("id") long id,
            @Param("start") LocalDateTime start
    );

    @Insert("""
        INSERT INTO notification (
            recipient_user_id,
            type,
            title,
            message,
            reference_type,
            reference_id,
            event_id,
            is_read,
            created_at
        )
        VALUES (
            #{seller},
            'SYSTEM_ANNOUNCEMENT',
            'Auction request decision',
            #{message},
            'AUCTION_REQUEST',
            CAST(#{id} AS CHAR),
            CONCAT('auction-request:', #{id}),
            0,
            UTC_TIMESTAMP(6)
        )
        """)
    void notifySeller(
            @Param("seller") long seller,
            @Param("id") long id,
            @Param("message") String message
    );

    // ==========================================
    // Scheduling and conflict prevention
    // ==========================================

    @Select("""
        SELECT id
        FROM auction_schedule_guard
        WHERE id = 1
        FOR UPDATE
        """)
    Long scheduleGuard();

    @Select("""
        SELECT COUNT(*)
        FROM auctions
        WHERE status IN (
            'SCHEDULED',
            'JOINING',
            'BIDDING'
        )
        AND starts_at <
            DATE_ADD(#{start}, INTERVAL 7 MINUTE)
        AND COALESCE(
            ends_at,
            DATE_ADD(starts_at, INTERVAL 7 MINUTE)
        ) > #{start}
        """)
    int overlaps(
            @Param("start") LocalDateTime start
    );

    // ==========================================
    // Product eligibility and stock reservation
    // ==========================================

    @Update("""
        UPDATE product
        SET stock = stock - 1
        WHERE id = #{id}
          AND seller_id = #{seller}
          AND stock > 0
        """)
    int reserve(
            @Param("id") long id,
            @Param("seller") long seller
    );

    @Select("""
        SELECT id
        FROM product
        WHERE id = #{id}
          AND seller_id = #{seller}
          AND stock > 0
          AND price > 0
        FOR UPDATE
        """)
    Long eligible(
            @Param("id") long id,
            @Param("seller") long seller
    );

    @Select("""
        SELECT COUNT(*)
        FROM auction_requests r
        LEFT JOIN auctions a
            ON a.id = r.auction_id
        WHERE r.product_id = #{id}
          AND (
              r.status = 'PENDING'
              OR (
                  r.status = 'APPROVED'
                  AND a.status IN (
                      'SCHEDULED',
                      'JOINING',
                      'BIDDING',
                      'SETTLING'
                  )
              )
          )
        """)
    int active(@Param("id") long id);

    // ==========================================
    // Seller auction requests
    // ==========================================

    @Insert("""
        INSERT INTO auction_requests (
            product_id,
            seller_id,
            proposed_starting_price,
            seller_note
        )
        VALUES (
            #{product},
            #{seller},
            #{price},
            #{note}
        )
        """)
    void submit(
            @Param("product") long product,
            @Param("seller") long seller,
            @Param("price") BigDecimal price,
            @Param("note") String note
    );

    @Select("""
        SELECT *
        FROM auction_requests
        WHERE seller_id = #{seller}
        ORDER BY id DESC
        LIMIT 200
        """)
    List<Map<String, Object>> mine(
            @Param("seller") long seller
    );

    @Update("""
        UPDATE auction_requests
        SET status = 'WITHDRAWN'
        WHERE id = #{id}
          AND seller_id = #{seller}
          AND status = 'PENDING'
        """)
    int withdraw(
            @Param("id") long id,
            @Param("seller") long seller
    );

    // ==========================================
    // Administrator request management
    // ==========================================

    @Select("""
        SELECT COUNT(*)
        FROM auction_requests
        WHERE status = 'PENDING'
        """)
    long pendingCount();

    @Select("""
        SELECT *
        FROM auction_requests
        ORDER BY id DESC
        LIMIT 200
        """)
    List<Map<String, Object>> all();

    @Select("""
        SELECT *
        FROM auction_requests
        WHERE id = #{id}
        FOR UPDATE
        """)
    Map<String, Object> lock(
            @Param("id") long id
    );

    @Update("""
        UPDATE auction_requests
        SET
            status = #{status},
            reviewed_by = #{admin},
            reviewed_at = UTC_TIMESTAMP(6),
            review_note = #{note},
            auction_id = #{auction}
        WHERE id = #{id}
          AND status = 'PENDING'
        """)
    int review(
            @Param("id") long id,
            @Param("status") String status,
            @Param("admin") long admin,
            @Param("note") String note,
            @Param("auction") Long auction
    );

    // ==========================================
    // Auction creation
    // ==========================================

    @Insert("""
        INSERT INTO auctions (
            auction_date,
            starts_at,
            product_id,
            seller_id,
            starting_price,
            capacity,
            stock_reserved
        )
        VALUES (
            #{day},
            #{start},
            #{product},
            #{seller},
            #{price},
            #{capacity},
            1
        )
        """)
    @Options(
            useGeneratedKeys = true,
            keyProperty = "id"
    )
    void schedule(Map<String, Object> row);

    // ==========================================
    // Automatic auction lifecycle
    // ==========================================

    @Select("""
        SELECT a.id
        FROM auctions a
        JOIN auction_requests r
            ON r.auction_id = a.id
        WHERE r.status = 'APPROVED'
          AND a.status = 'SCHEDULED'
          AND a.starts_at <= UTC_TIMESTAMP(6)
        ORDER BY a.starts_at, a.id
        LIMIT 50
        """)
    List<Long> dueApproved();

    @Select("""
        SELECT *
        FROM auctions
        WHERE status IN (
            'SCHEDULED',
            'JOINING',
            'BIDDING'
        )
          AND product_id IS NOT NULL
        ORDER BY starts_at, id
        LIMIT 200
        """)
    List<Auction> upcoming();
}