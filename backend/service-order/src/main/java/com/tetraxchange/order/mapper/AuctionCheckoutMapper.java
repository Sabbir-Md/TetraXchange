package com.tetraxchange.order.mapper;

import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;

@Mapper
public interface AuctionCheckoutMapper {
    @Update("UPDATE product p JOIN orders o ON o.product_id=p.id SET p.stock=p.stock+1 WHERE o.id=#{id} AND o.auction_id IS NOT NULL AND o.status='CANCELLED'")
    int restoreCancelledAuctionOrder(long id);

    record Winner(long id, long productId, long sellerId, long winnerUserId,
                  BigDecimal highestAmount, String status, boolean stockReserved, boolean expired) {}

    @Select("SELECT id, product_id AS productId, seller_id AS sellerId, winner_user_id AS winnerUserId, highest_amount AS highestAmount, status, stock_reserved AS stockReserved, COALESCE(checkout_deadline<=UTC_TIMESTAMP(6),0) AS expired FROM auctions WHERE id = #{id} AND winner_user_id IS NOT NULL FOR UPDATE")
    Winner lockWinner(@Param("id") long id);

    @Select("SELECT id FROM orders WHERE auction_id = #{id}")
    Long existingOrder(@Param("id") long id);

    @Update("UPDATE product SET stock = stock - 1 WHERE id = #{id} AND seller_id = #{seller} AND stock > 0")
    int reserve(@Param("id") long id, @Param("seller") long seller);

    @Update("UPDATE orders SET auction_id = #{auction} WHERE id = #{order}")
    int link(@Param("auction") long auction, @Param("order") long order);

    @Update("UPDATE auction_settlements SET step = 'DONE', order_id = #{order}, lease_token = NULL, lease_until = NULL WHERE auction_id = #{auction} AND step = 'RESERVE'")
    int settle(@Param("auction") long auction, @Param("order") String order);

    @Update("UPDATE auctions SET status = 'COMPLETED', stock_reserved=0, revision = revision + 1 WHERE id = #{id} AND status = 'SETTLING'")
    int complete(@Param("id") long id);
}
