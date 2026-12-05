package com.tetraxchange.trading.mapper;

import com.tetraxchange.common.Trade;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TradeMapper {

    @Insert("""
        INSERT INTO trades
        (product_id, buyer_id, seller_id, offered_price,
         message, status, created_at, updated_at)
        VALUES
        (#{productId}, #{buyerId}, #{sellerId}, #{offeredPrice},
         #{message}, #{status}, #{createdAt}, #{updatedAt})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertTrade(Trade trade);

    @Select("""
        SELECT id, product_id, buyer_id, seller_id,
               offered_price, message, status, created_at, updated_at
        FROM trades
        WHERE id = #{id}
        """)
    @Results(id = "tradeResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "buyerId", column = "buyer_id"),
            @Result(property = "sellerId", column = "seller_id"),
            @Result(property = "offeredPrice", column = "offered_price"),
            @Result(property = "message", column = "message"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    Trade findById(@Param("id") Long id);

    @Select("""
        SELECT id, product_id, buyer_id, seller_id,
               offered_price, message, status, created_at, updated_at
        FROM trades
        ORDER BY created_at DESC
        """)
    @ResultMap("tradeResultMap")
    List<Trade> findAll();

    @Update("""
        UPDATE trades
        SET offered_price = #{offeredPrice},
            message = #{message},
            status = #{status},
            updated_at = #{updatedAt}
        WHERE id = #{id}
        """)
    int updateTrade(Trade trade);
}
