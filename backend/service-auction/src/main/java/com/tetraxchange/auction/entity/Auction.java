package com.tetraxchange.auction.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Auction {

    private long id;
    private LocalDate auctionDate;
    private LocalDateTime startsAt;
    private LocalDateTime entryClosesAt;
    private LocalDateTime endsAt;
    private LocalDateTime checkoutDeadline;
    private Long productId;
    private Long sellerId;
    private BigDecimal startingPrice;
    private int capacity;
    private int joinedCount;
    private String status;
    private Long highestBidId;
    private BigDecimal highestAmount;
    private Long winnerUserId;
    private long revision;
}