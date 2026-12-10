package com.tetraxchange.trading.mapper;

import com.tetraxchange.common.Trade;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TradeMapper {

    @Insert("""
        INSERT INTO trades (
            requester_id,
            recipient_id,
            offered_product_id,
            requested_product_id,
            message,
            status,
            requester_confirmed,
            recipient_confirmed
        )
        VALUES (
            #{requesterId},
            #{recipientId},
            #{offeredProductId},
            #{requestedProductId},
            #{message},
            #{status},
            #{requesterConfirmed},
            #{recipientConfirmed}
        )
        """)
    @Options(
            useGeneratedKeys = true,
            keyProperty = "id"
    )
    int insertTrade(Trade trade);

    @Select("""
        SELECT *
        FROM trades
        WHERE id = #{id}
        """)
    @Results(id = "tradeResultMap", value = {
            @Result(property = "id",
                    column = "id", id = true),
            @Result(property = "requesterId",
                    column = "requester_id"),
            @Result(property = "recipientId",
                    column = "recipient_id"),
            @Result(property = "offeredProductId",
                    column = "offered_product_id"),
            @Result(property = "requestedProductId",
                    column = "requested_product_id"),
            @Result(property = "message",
                    column = "message"),
            @Result(property = "status",
                    column = "status"),
            @Result(property = "requesterConfirmed",
                    column = "requester_confirmed"),
            @Result(property = "recipientConfirmed",
                    column = "recipient_confirmed"),
            @Result(property = "createdAt",
                    column = "created_at"),
            @Result(property = "updatedAt",
                    column = "updated_at")
    })
    Trade findById(@Param("id") Long id);

    @Select("""
        SELECT *
        FROM trades
        WHERE id = #{id}
        FOR UPDATE
        """)
    @ResultMap("tradeResultMap")
    Trade findByIdForUpdate(@Param("id") Long id);

    @Select("""
        SELECT *
        FROM trades
        WHERE requester_id = #{userId}
           OR recipient_id = #{userId}
        ORDER BY id DESC
        LIMIT 100
        """)
    @ResultMap("tradeResultMap")
    List<Trade> findByParticipant(
            @Param("userId") Long userId
    );

    @Select("""
        SELECT *
        FROM trades
        WHERE requester_id = #{userId}
        ORDER BY id DESC
        LIMIT 100
        """)
    @ResultMap("tradeResultMap")
    List<Trade> findOutgoing(
            @Param("userId") Long userId
    );

    @Select("""
        SELECT *
        FROM trades
        WHERE recipient_id = #{userId}
        ORDER BY id DESC
        LIMIT 100
        """)
    @ResultMap("tradeResultMap")
    List<Trade> findIncoming(
            @Param("userId") Long userId
    );

    @Update("""
        UPDATE trades
        SET status = #{newStatus},
            updated_at = CURRENT_TIMESTAMP
        WHERE id = #{id}
          AND status = #{currentStatus}
        """)
    int updateStatus(
            @Param("id") Long id,
            @Param("currentStatus") String currentStatus,
            @Param("newStatus") String newStatus
    );

    @Update("""
        UPDATE trades
        SET requester_confirmed = #{requesterConfirmed},
            recipient_confirmed = #{recipientConfirmed},
            status = #{status},
            updated_at = CURRENT_TIMESTAMP
        WHERE id = #{id}
          AND status = 'ACCEPTED'
        """)
    int updateConfirmation(Trade trade);
}