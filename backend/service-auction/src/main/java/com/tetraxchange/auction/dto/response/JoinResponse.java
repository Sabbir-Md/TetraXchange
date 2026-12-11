package com.tetraxchange.auction.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JoinResponse {

    private boolean joined;
    private String reason;
    private AuctionResponse auction;
}