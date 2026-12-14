package com.tetraxchange.auction.service.impl;

import com.tetraxchange.auction.dto.request.BidRequest;
import com.tetraxchange.auction.dto.response.AuctionResponse;
import com.tetraxchange.auction.dto.response.JoinResponse;
import com.tetraxchange.auction.entity.Auction;
import com.tetraxchange.auction.entity.Bid;
import com.tetraxchange.auction.mapper.AuctionMapper;
import com.tetraxchange.auction.mapper.BidMapper;
import com.tetraxchange.auction.mapper.SettlementMapper;
import com.tetraxchange.auction.service.AuctionChanged;
import com.tetraxchange.auction.service.IAuctionService;
import com.tetraxchange.auction.service.RedisAdmission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class AuctionServiceImpl implements IAuctionService {

    private static final int MINIMUM_PARTICIPANTS = 5;
    private static final int BIDDING_MINUTES = 5;
    private static final BigDecimal BID_INCREMENT = new BigDecimal("0.01");
    private static final BigDecimal MAX_BID = new BigDecimal("9999999999.99");

    private final AuctionMapper auctions;
    private final BidMapper bids;
    private final SettlementMapper settlements;
    private final RedisAdmission admission;
    private final ApplicationEventPublisher events;
    private final ZoneId zone;

    public AuctionServiceImpl(
            AuctionMapper auctions,
            BidMapper bids,
            SettlementMapper settlements,
            RedisAdmission admission,
            ApplicationEventPublisher events,
            @Value("${auction.zone}") String zone) {

        this.auctions = auctions;
        this.bids = bids;
        this.settlements = settlements;
        this.admission = admission;
        this.events = events;
        this.zone = ZoneId.of(zone);
    }

    @Override
    public AuctionResponse today() {
        return view(requireAuction(auctions.findByDay(businessDate(auctions.utcNow()))));
    }

    @Override
    public AuctionResponse status(long auctionId) {
        return view(requireAuction(auctions.findById(auctionId)));
    }

    @Override
    @Transactional
    public JoinResponse join(long auctionId, long userId) {
        Auction auction = requireAuction(auctions.lockById(auctionId));
        List<Long> participants = auctions.lockParticipants(auctionId);

        if (userId <= 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid participant");
        }
        if (participants.contains(userId)) {
            return new JoinResponse(true, "ALREADY_JOINED", view(auction));
        }
        if (participants.size() >= auction.getCapacity()) {
            return new JoinResponse(false, "FULL", view(auction));
        }

        LocalDateTime now = auctions.utcNow();
        if (!"JOINING".equals(auction.getStatus()) || !now.isBefore(auction.getEntryClosesAt())) {
            return new JoinResponse(false, "ENTRY_CLOSED", view(auction));
        }
        if (Long.valueOf(userId).equals(auction.getSellerId())) {
            return new JoinResponse(false, "SELLER_CANNOT_JOIN", view(auction));
        }
        if (!admission.accept(auctionId, userId, auction.getCapacity(), participants)) {
            return new JoinResponse(false, "FULL", view(auction));
        }

        // Check the deadline again after the Redis call.
        now = auctions.utcNow();
        if (!now.isBefore(auction.getEntryClosesAt())) {
            return new JoinResponse(false, "ENTRY_CLOSED", view(auction));
        }

        auctions.insertParticipant(auctionId, userId);
        auction.setJoinedCount(participants.size() + 1);

        if (auction.getJoinedCount() == auction.getCapacity()) {
            auction.setStatus("BIDDING");
            auction.setEndsAt(now.plusMinutes(BIDDING_MINUTES));
        }

        auctions.updateAdmission(auction);
        return new JoinResponse(true, "JOINED", changed(auctionId));
    }

    @Override
    @Transactional
    public AuctionResponse bid(long auctionId, long userId, BidRequest request) {
        BigDecimal amount = request == null ? null : request.getAmount();

        if (amount == null || request.getRequestId() == null || amount.signum() <= 0
                || amount.scale() > 2 || amount.compareTo(MAX_BID) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Supply requestId and a valid amount");
        }

        Auction auction = requireAuction(auctions.lockById(auctionId));

        if (userId <= 0 || !auctions.lockParticipants(auctionId).contains(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only joined bidders can bid");
        }

        Bid bid = new Bid();
        bid.setAuctionId(auctionId);
        bid.setBidderId(userId);
        bid.setRequestId(request.getRequestId().toString());
        bid.setAmount(amount);

        Bid previous = bids.findRequest(bid);
        if (previous != null) {
            if (previous.getAmount().compareTo(amount) != 0) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "requestId already used");
            }
            return view(auction);
        }

        if (!"BIDDING".equals(auction.getStatus())
                || !auctions.utcNow().isBefore(auction.getEndsAt())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bidding is closed");
        }

        BigDecimal minimum = auction.getHighestAmount() == null
                ? auction.getStartingPrice()
                : auction.getHighestAmount().add(BID_INCREMENT);

        if (amount.compareTo(minimum) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Bid below the minimum");
        }

        bids.insert(bid);
        auction.setHighestBidId(bid.getId());
        auction.setHighestAmount(amount);
        auction.setWinnerUserId(userId);
        auctions.updateHighestBid(auction);

        return changed(auctionId);
    }

    @Transactional
    public void open(long auctionId, long productId, long sellerId, BigDecimal startingPrice) {
        Auction auction = requireAuction(auctions.lockById(auctionId));
        LocalDateTime now = auctions.utcNow();

        if (productId <= 0 || sellerId <= 0 || startingPrice == null
                || startingPrice.signum() <= 0 || startingPrice.scale() > 2
                || startingPrice.compareTo(MAX_BID) > 0) {
            throw new IllegalArgumentException("Invalid auction product or starting price");
        }

        if ("SCHEDULED".equals(auction.getStatus())
                && !now.isBefore(auction.getStartsAt())
                && auction.getAuctionDate().equals(businessDate(now))) {
            auctions.open(auctionId, productId, sellerId, startingPrice, now.plusMinutes(2));
            changed(auctionId);
        }
    }

    @Transactional
    public void transition(long auctionId) {
        Auction auction = requireAuction(auctions.lockById(auctionId));
        LocalDateTime now = auctions.utcNow();

        switch (auction.getStatus()) {
            case "SCHEDULED" -> {
                if (!auction.getAuctionDate().isBefore(businessDate(now))) {
                    return;
                }
                auctions.setStatus(auctionId, "CANCELLED");
            }
            case "JOINING" -> {
                if (now.isBefore(auction.getEntryClosesAt())) {
                    return;
                }

                boolean canStart = auction.getJoinedCount() >= MINIMUM_PARTICIPANTS;
                auction.setStatus(canStart ? "BIDDING" : "CANCELLED");

                if (canStart) {
                    auction.setEndsAt(now.plusMinutes(BIDDING_MINUTES));
                }

                auctions.updateAdmission(auction);
            }
            case "BIDDING" -> {
                if (now.isBefore(auction.getEndsAt())) {
                    return;
                }

                if (auction.getHighestBidId() == null) {
                    auctions.setStatus(auctionId, "CANCELLED");
                } else {
                    settlements.enqueue(auction);
                    auctions.setCheckoutDeadline(auctionId);
                    auctions.setStatus(auctionId, "SETTLING");
                }
            }
            case "SETTLING" -> {
                if (auctions.checkoutExpired(auctionId)==0) return;
                auctions.expireSettlement(auctionId);
                auctions.setStatus(auctionId, "CANCELLED");
            }
            default -> {
                return;
            }
        }

        if ("CANCELLED".equals(auctions.findById(auctionId).getStatus())) auctions.releaseStock(auctionId);
        changed(auctionId);
    }

    @Transactional
    public void cancel(long id,long admin,String reason) {
        Auction auction=requireAuction(auctions.lockById(id));
        if (!List.of("SCHEDULED","JOINING","BIDDING").contains(auction.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Auction cannot be cancelled");
        auctions.setStatus(id,"CANCELLED");
        auctions.auditCancellation(id,admin,reason);
        auctions.releaseStock(id);
        changed(id);
    }

    private LocalDate businessDate(LocalDateTime utc) {
        return utc.atOffset(ZoneOffset.UTC).atZoneSameInstant(zone).toLocalDate();
    }

    private AuctionResponse changed(long id) {
        AuctionResponse response = status(id);
        events.publishEvent(new AuctionChanged(response));
        return response;
    }

    private Auction requireAuction(Auction auction) {
        if (auction == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Auction not found");
        }
        return auction;
    }

    public static AuctionResponse view(Auction auction) {

        return new AuctionResponse(

                auction.getId(),

                auction.getAuctionDate(),

                auction.getProductId(),

                auction.getStatus(),

                auction.getCapacity(),

                auction.getJoinedCount(),

                auction.getStartingPrice(),

                auction.getHighestAmount(),

                utcInstant(auction.getStartsAt()),

                utcInstant(auction.getEntryClosesAt()),

                utcInstant(auction.getEndsAt()),

                auction.getRevision(),

                utcInstant(auction.getCheckoutDeadline())

        );
    }

    private static Instant utcInstant(LocalDateTime time) {
        return time == null ? null : time.toInstant(ZoneOffset.UTC);
    }
}