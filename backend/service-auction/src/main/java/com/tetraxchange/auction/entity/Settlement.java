package com.tetraxchange.auction.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Settlement {

    private long auctionId;
    private long productId;
    private long sellerId;
    private long winnerUserId;
    private BigDecimal amount;
    private String step;
    private String orderId;
}