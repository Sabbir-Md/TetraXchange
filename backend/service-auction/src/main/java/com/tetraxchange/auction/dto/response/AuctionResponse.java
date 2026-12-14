package com.tetraxchange.auction.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class AuctionResponse {

    private long id;
    private LocalDate auctionDate;
    private Long productId;
    private String status;
    private int capacity;
    private int joinedCount;
    private BigDecimal startingPrice;
    private BigDecimal highestAmount;
    private Instant startsAt;
    private Instant entryClosesAt;
    private Instant endsAt;
    private long revision;
    private Instant checkoutDeadline;
}