
package com.tetraxchange.order.mapper;

import com.tetraxchange.common.Order;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {

    @Insert("""
        INSERT INTO orders
        (trade_id, product_id, buyer_id, seller_id, total_price,
         status, created_at, updated_at)
        VALUES
        (#{tradeId}, #{productId}, #{buyerId}, #{sellerId}, #{totalPrice},
         #{status}, NOW(), NOW())
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertOrder(Order order);

    @Select("SELECT COUNT(*) > 0 FROM orders WHERE trade_id = #{tradeId}")
    boolean existsByTradeId(Long tradeId);

    @Select("SELECT * FROM orders WHERE id = #{id}")
    @Results(id = "orderResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "tradeId", column = "trade_id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "buyerId", column = "buyer_id"),
            @Result(property = "sellerId", column = "seller_id"),
            @Result(property = "totalPrice", column = "total_price"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    Order findById(Long id);

    @Select("SELECT * FROM orders ORDER BY id DESC")
    @ResultMap("orderResultMap")
    List<Order> findAll();

    @Update("""
        UPDATE orders
        SET status = #{status}, updated_at = NOW()
        WHERE id = #{id}
        """)
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
