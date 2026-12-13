
package com.tetraxchange.order.mapper;

import com.tetraxchange.common.Order;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {

    @Insert("""
        INSERT INTO orders
        (trade_id, product_id, buyer_id, seller_id,
         total_price, status, delivery_address, created_at, updated_at)
        VALUES
        (#{tradeId}, #{productId}, #{buyerId}, #{sellerId},
         #{totalPrice}, #{status}, #{deliveryAddress}, NOW(), NOW())
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertOrder(Order order);

    @Select("SELECT * FROM orders WHERE id = #{id}")
    @Results(id = "orderResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "tradeId", column = "trade_id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "buyerId", column = "buyer_id"),
            @Result(property = "sellerId", column = "seller_id"),
            @Result(property = "totalPrice", column = "total_price"),
            @Result(property = "status", column = "status"),
            @Result(property = "deliveryAddress", column = "delivery_address"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    Order findById(@Param("id") Long id);

    @Select("""
        SELECT * FROM orders
        WHERE buyer_id = #{userId}
           OR seller_id = #{userId}
        ORDER BY id DESC
        LIMIT 100
        """)
    @ResultMap("orderResultMap")
    List<Order> findByParticipant(@Param("userId") Long userId);

    @Select("""
        SELECT * FROM orders
        WHERE buyer_id = #{buyerId}
        ORDER BY id DESC
        LIMIT 100
        """)
    @ResultMap("orderResultMap")
    List<Order> findByBuyer(@Param("buyerId") Long buyerId);

    @Select("""
        SELECT * FROM orders
        WHERE seller_id = #{sellerId}
        ORDER BY id DESC
        LIMIT 100
        """)
    @ResultMap("orderResultMap")
    List<Order> findBySeller(@Param("sellerId") Long sellerId);

    @Update("""
        UPDATE orders
        SET status = #{newStatus}, updated_at = NOW()
        WHERE id = #{id}
          AND status = #{currentStatus}
        """)
    int updateStatus(
            @Param("id") Long id,
            @Param("currentStatus") String currentStatus,
            @Param("newStatus") String newStatus
    );


    @Select("""
    SELECT id, trade_id, product_id, buyer_id,
           seller_id, total_price, status,
           created_at, updated_at
    FROM orders
    WHERE (#{status} IS NULL OR status = #{status})
    ORDER BY id DESC
    LIMIT #{size} OFFSET #{offset}
    """)
    @ResultMap("orderResultMap")
    List<Order> findAdminOrders(
            @Param("status") String status,
            @Param("size") int size,
            @Param("offset") long offset
    );

    @Select("""
    SELECT COUNT(*)
    FROM orders
    WHERE (#{status} IS NULL OR status = #{status})
    """)
    long countAdminOrders(
            @Param("status") String status
    );

    @Select("""
    SELECT status, COUNT(*) AS total
    FROM orders
    GROUP BY status
    """)
    List<java.util.Map<String, Object>> adminStatistics();

}
