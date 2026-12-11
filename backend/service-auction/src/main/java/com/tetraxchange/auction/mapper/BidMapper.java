package com.tetraxchange.auction.mapper;

import com.tetraxchange.auction.entity.Bid;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

public interface BidMapper {

    @Select("""
            SELECT * FROM bids
            WHERE auction_id = #{auctionId}
              AND bidder_id = #{bidderId}
              AND request_id = #{requestId}
            FOR UPDATE
            """)
    Bid findRequest(Bid bid);

    @Insert("""
            INSERT INTO bids (auction_id, bidder_id, request_id, amount, created_at)
            VALUES (#{auctionId}, #{bidderId}, #{requestId}, #{amount}, UTC_TIMESTAMP(6))
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Bid bid);
}