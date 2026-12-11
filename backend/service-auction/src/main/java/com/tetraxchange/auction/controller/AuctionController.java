package com.tetraxchange.auction.controller;

import com.tetraxchange.auction.config.BidderIdentity;
import com.tetraxchange.auction.dto.request.BidRequest;
import com.tetraxchange.auction.dto.response.AuctionResponse;
import com.tetraxchange.auction.dto.response.JoinResponse;
import com.tetraxchange.auction.service.AuctionChanged;
import com.tetraxchange.auction.service.IAuctionService;
import com.tetraxchange.common.Result;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/auctions")
public class AuctionController {

    private static final Logger log = LoggerFactory.getLogger(AuctionController.class);

    @Resource
    private IAuctionService auctionService;

    @Resource
    private BidderIdentity identity;

    @Resource
    private SimpMessagingTemplate broker;

    @Resource
    private com.tetraxchange.auction.mapper.AuctionMapper auctions;

    @GetMapping("/{id}/participation")
    public Result<Map<String, Object>> participation(@PathVariable("id") long id, Principal principal) {
        long uid = identity.requireUserId(principal);
        var auction = auctions.findById(id);
        if (auction == null) throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Auction not found");
        boolean ended = java.util.Set.of("SETTLING", "COMPLETED", "FINISHED").contains(auction.getStatus());
        return Result.success(Map.of("joined", auctions.participation(id, uid) > 0,
                "winner", ended && Long.valueOf(uid).equals(auction.getWinnerUserId())));
    }

    @GetMapping("/today")
    public Result<AuctionResponse> today() {
        return Result.success(auctionService.today());
    }

    @GetMapping("/{id}")
    public Result<AuctionResponse> status(@PathVariable("id") long id) {
        return Result.success(auctionService.status(id));
    }

    @PostMapping("/{id}/join")
    public Result<JoinResponse> join(
            @PathVariable("id") long id, Principal principal) {

        long userId = identity.requireUserId(principal);
        return Result.success(auctionService.join(id, userId));
    }

    @MessageMapping("/auctions/{id}/bid")
    @SendToUser(value = "/queue/auction-ack", broadcast = false)
    public Map<String, Object> bid(
            @DestinationVariable("id") long id,
            BidRequest request,
            Principal principal) {

        long userId = identity.requireUserId(principal);
        AuctionResponse auction = auctionService.bid(id, userId, request);

        return Map.of("requestId", request.getRequestId(), "auction", auction);
    }

    @MessageExceptionHandler(ResponseStatusException.class)
    @SendToUser(value = "/queue/auction-errors", broadcast = false)
    public Map<String, Object> bidError(ResponseStatusException error) {
        return Map.of("status", error.getStatusCode().value(),
                "message", error.getReason());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void broadcast(AuctionChanged event) {
        AuctionResponse auction = event.auction();

        try {
            broker.convertAndSend("/topic/auctions/" + auction.getId(), auction);
        } catch (RuntimeException ex) {
            log.warn("Could not broadcast auction {} revision {}",
                    auction.getId(), auction.getRevision(), ex);
        }
    }
}