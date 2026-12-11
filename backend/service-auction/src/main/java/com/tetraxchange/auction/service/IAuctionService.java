package com.tetraxchange.auction.service;

import com.tetraxchange.auction.dto.request.BidRequest;
import com.tetraxchange.auction.dto.response.AuctionResponse;
import com.tetraxchange.auction.dto.response.JoinResponse;

public interface IAuctionService {

    AuctionResponse today();

    AuctionResponse status(long auctionId);

    JoinResponse join(long auctionId, long userId);

    AuctionResponse bid(long auctionId, long userId, BidRequest request);
}