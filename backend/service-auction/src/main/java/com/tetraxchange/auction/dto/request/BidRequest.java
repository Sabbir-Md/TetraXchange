package com.tetraxchange.auction.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class BidRequest {

    private UUID requestId;
    private BigDecimal amount;
}