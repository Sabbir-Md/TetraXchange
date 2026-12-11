package com.tetraxchange.auction.mapper;

import com.tetraxchange.auction.entity.Auction;
import com.tetraxchange.auction.entity.Settlement;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface SettlementMapper {

    @Insert("""
            INSERT INTO auction_settlements (
                auction_id, product_id, seller_id, winner_user_id,
                amount, step, next_attempt_at
            )
            VALUES (
                #{id}, #{productId}, #{sellerId}, #{winnerUserId},
                #{highestAmount}, 'RESERVE', UTC_TIMESTAMP(6)
            )
            """)
    void enqueue(Auction auction);

    @Select("""
            SELECT * FROM auction_settlements
            WHERE step NOT IN ('DONE', 'FAILED')
              AND next_attempt_at <= UTC_TIMESTAMP(6)
              AND (lease_until IS NULL OR lease_until <= UTC_TIMESTAMP(6))
            ORDER BY next_attempt_at, auction_id
            LIMIT 20
            """)
    List<Settlement> ready();

    @Update("""
            UPDATE auction_settlements
            SET lease_token = #{token},
                lease_until = UTC_TIMESTAMP(6) + INTERVAL 45 SECOND
            WHERE auction_id = #{id}
              AND step = #{step}
              AND next_attempt_at <= UTC_TIMESTAMP(6)
              AND (lease_until IS NULL OR lease_until <= UTC_TIMESTAMP(6))
            """)
    int claim(@Param("id") long id,
              @Param("step") String step,
              @Param("token") String token);

    @Update("""
            UPDATE auction_settlements
            SET step = #{step}, order_id = #{orderId},
                lease_token = NULL, lease_until = NULL,
                next_attempt_at = UTC_TIMESTAMP(6)
            WHERE auction_id = #{id} AND lease_token = #{token}
            """)
    int advance(@Param("id") long id,
                @Param("token") String token,
                @Param("step") String step,
                @Param("orderId") String orderId);

    @Update("""
            UPDATE auction_settlements
            SET lease_token = NULL, lease_until = NULL,
                next_attempt_at = UTC_TIMESTAMP(6) + INTERVAL 30 SECOND
            WHERE auction_id = #{id} AND lease_token = #{token}
            """)
    void retry(@Param("id") long id, @Param("token") String token);
}