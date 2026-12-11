package com.tetraxchange.auction.service.impl;

import com.tetraxchange.auction.dto.request.BidRequest;
import com.tetraxchange.auction.entity.Auction;
import com.tetraxchange.auction.entity.Bid;
import com.tetraxchange.auction.mapper.AuctionMapper;
import com.tetraxchange.auction.mapper.BidMapper;
import com.tetraxchange.auction.mapper.SettlementMapper;
import com.tetraxchange.auction.service.RedisAdmission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuctionServiceImplTest {
    private AuctionMapper auctions;
    private BidMapper bids;
    private RedisAdmission admission;
    private AuctionServiceImpl service;
    private Auction auction;

    @BeforeEach
    void setUp() {
        auctions = mock(AuctionMapper.class);
        bids = mock(BidMapper.class);
        admission = mock(RedisAdmission.class);
        service = new AuctionServiceImpl(
                auctions, bids, mock(SettlementMapper.class),
                admission, mock(ApplicationEventPublisher.class), "UTC");
        auction = new Auction();
        auction.setId(17L);
        auction.setAuctionDate(java.time.LocalDate.of(2026, 12, 11));
        auction.setCapacity(5);
        auction.setJoinedCount(1);
        auction.setStatus("BIDDING");
        auction.setStartingPrice(new BigDecimal("100.00"));
        auction.setEndsAt(LocalDateTime.of(2026, 12, 11, 16, 0));
        when(auctions.lockById(17L)).thenReturn(auction);
        when(auctions.findById(17L)).thenReturn(auction);
        when(auctions.utcNow()).thenReturn(LocalDateTime.of(2026, 12, 11, 15, 0));
        when(auctions.lockParticipants(17L)).thenReturn(List.of(3L));
    }

    @Test
    void rejectsBidFromNonParticipant() {
        BidRequest req = request("150.00");
        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> service.bid(17L, 99L, req)).getStatusCode().value());
        verify(bids, never()).insert(any());
    }

    @Test
    void rejectsBidBelowStartingPrice() {
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> service.bid(17L, 3L, request("99.99"))).getStatusCode().value());
        verify(bids, never()).insert(any());
    }

    @Test
    void rejectsInvalidBidPrecision() {
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> service.bid(17L, 3L, request("100.001"))).getStatusCode().value());
        verify(bids, never()).insert(any());
    }

    @Test
    void rejectsExpiredBid() {
        when(auctions.utcNow()).thenReturn(LocalDateTime.of(2026, 12, 11, 16, 0));
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> service.bid(17L, 3L, request("100.00"))).getStatusCode().value());
        verify(bids, never()).insert(any());
    }

    @Test
    void repeatedRequestIdDoesNotInsertAnotherBid() {
        BidRequest req = request("125.00");
        Bid previous = new Bid();
        previous.setAmount(new BigDecimal("125.00"));
        when(bids.findRequest(any(Bid.class))).thenReturn(previous);
        assertNotNull(service.bid(17L, 3L, req));
        verify(bids, never()).insert(any());
    }

    @Test
    void rejectJoinFromAuctionSeller() {
        auction.setStatus("JOINING");
        auction.setSellerId(3L);
        auction.setJoinedCount(0);
        auction.setEntryClosesAt(LocalDateTime.of(2026, 12, 11, 15, 10));
        when(auctions.lockParticipants(17L)).thenReturn(List.of());
        assertEquals("SELLER_CANNOT_JOIN", service.join(17L, 3L).getReason());
        verifyNoInteractions(admission);
    }

    private BidRequest request(String amount) {
        BidRequest req = new BidRequest();
        req.setRequestId(UUID.randomUUID());
        req.setAmount(new BigDecimal(amount));
        return req;
    }
}
