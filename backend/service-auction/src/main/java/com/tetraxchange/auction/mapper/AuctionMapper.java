package com.tetraxchange.auction.mapper;

import com.tetraxchange.auction.entity.Auction;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AuctionMapper {
    @Update("UPDATE auctions SET cancelled_by=#{admin}, cancellation_reason=#{reason}, cancelled_at=UTC_TIMESTAMP(6) WHERE id=#{id}")
    void auditCancellation(@Param("id") long id,@Param("admin") long admin,@Param("reason") String reason);


    @Select("SELECT UTC_TIMESTAMP(6)")
    LocalDateTime utcNow();

    @Select("SELECT * FROM auctions WHERE auction_date = #{day} ORDER BY CASE WHEN status IN ('JOINING','BIDDING') THEN 0 WHEN status = 'SCHEDULED' THEN 1 ELSE 2 END, starts_at, id LIMIT 1")
    Auction findByDay(LocalDate day);

    @Select("SELECT * FROM auctions WHERE id = #{id}")
    Auction findById(long id);

    @Select("SELECT * FROM auctions WHERE id = #{id} FOR UPDATE")
    Auction lockById(long id);

    @Select("""
            SELECT user_id FROM auction_participants
            WHERE auction_id = #{auctionId} FOR UPDATE
            """)
    List<Long> lockParticipants(long auctionId);

    @Select("SELECT COUNT(*) FROM auction_participants WHERE auction_id = #{id} AND user_id = #{uid}")
    int participation(@Param("id") long id, @Param("uid") long uid);

    @Insert("""
            INSERT INTO auction_participants (auction_id, user_id, joined_at)
            VALUES (#{auctionId}, #{userId}, UTC_TIMESTAMP(6))
            """)
    void insertParticipant(@Param("auctionId") long auctionId,
                           @Param("userId") long userId);

    @Insert("""
            INSERT INTO auctions (auction_date, starts_at, capacity)
            VALUES (#{day}, #{start}, #{capacity})
            ON DUPLICATE KEY UPDATE id = id
            """)
    void plan(@Param("day") LocalDate day,
              @Param("start") LocalDateTime start,
              @Param("capacity") int capacity);

    @Select("""
            SELECT id FROM auctions
            WHERE (status = 'JOINING' AND entry_closes_at <= UTC_TIMESTAMP(6))
               OR (status = 'BIDDING' AND ends_at <= UTC_TIMESTAMP(6))
               OR (status = 'SCHEDULED' AND auction_date < #{today})
               OR (status = 'SETTLING' AND checkout_deadline <= UTC_TIMESTAMP(6))
            ORDER BY id LIMIT 50
            """)
    List<Long> dueTransitions(LocalDate today);

    @Update("""
            UPDATE auctions
            SET product_id = #{productId}, seller_id = #{sellerId},
                starting_price = #{price}, entry_closes_at = #{deadline},
                status = 'JOINING', revision = revision + 1
            WHERE id = #{id} AND status = 'SCHEDULED'
            """)
    void open(@Param("id") long id,
              @Param("productId") long productId,
              @Param("sellerId") long sellerId,
              @Param("price") BigDecimal price,
              @Param("deadline") LocalDateTime deadline);

    @Update("""
            UPDATE auctions
            SET joined_count = #{joinedCount}, status = #{status},
                ends_at = #{endsAt}, revision = revision + 1
            WHERE id = #{id}
            """)
    void updateAdmission(Auction auction);

    @Update("""
            UPDATE auctions
            SET highest_bid_id = #{highestBidId}, highest_amount = #{highestAmount},
                winner_user_id = #{winnerUserId}, revision = revision + 1
            WHERE id = #{id}
            """)
    void updateHighestBid(Auction auction);

    @Update("UPDATE product p JOIN auctions a ON a.product_id=p.id SET p.stock=p.stock+1,a.stock_reserved=0 WHERE a.id=#{id} AND a.stock_reserved=1")
    int releaseStock(long id);

    @Update("UPDATE auctions SET checkout_deadline=UTC_TIMESTAMP(6)+INTERVAL 24 HOUR WHERE id=#{id}")
    void setCheckoutDeadline(long id);

    @Update("UPDATE auction_settlements SET step='FAILED',lease_token=NULL,lease_until=NULL WHERE auction_id=#{id} AND step='RESERVE'")
    void expireSettlement(long id);

    @Select("SELECT COUNT(*) FROM auctions WHERE id=#{id} AND checkout_deadline<=UTC_TIMESTAMP(6)")
    int checkoutExpired(long id);

    @Update("""
            UPDATE auctions SET status = #{status}, revision = revision + 1
            WHERE id = #{id}
            """)
    void setStatus(@Param("id") long id, @Param("status") String status);



    @Select("""
    SELECT *
    FROM auctions
    WHERE (#{status} IS NULL OR status = #{status})
    ORDER BY id DESC
    LIMIT #{size} OFFSET #{offset}
    """)
    List<Auction> findAdminAuctions(
            @Param("status") String status,
            @Param("size") int size,
            @Param("offset") long offset
    );

    @Select("""
    SELECT COUNT(*)
    FROM auctions
    WHERE (#{status} IS NULL OR status = #{status})
    """)
    long countAdminAuctions(
            @Param("status") String status
    );

    @Select("""
    SELECT status, COUNT(*) AS total
    FROM auctions
    GROUP BY status
    """)
    List<java.util.Map<String, Object>> adminStatistics();
}