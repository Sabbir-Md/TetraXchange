package com.tetraxchange.auction.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Bid {

    private Long id;
    private long auctionId;
    private long bidderId;
    private String requestId;
    private BigDecimal amount;
}