package com.tetraxchange.auction.controller;

import com.tetraxchange.auction.config.BidderIdentity;
import com.tetraxchange.auction.mapper.AuctionHistoryMapper;
import com.tetraxchange.common.Result;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/auctions")
public class AuctionHistoryController {

    private final AuctionHistoryMapper history;
    private final BidderIdentity identity;

    public AuctionHistoryController(
            AuctionHistoryMapper history,
            BidderIdentity identity
    ) {
        this.history = history;
        this.identity = identity;
    }

    private void validatePage(int page, int size) {

        if (page < 1 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }
    }

    private long offset(int page, int size) {
        return (long) (page - 1) * size;
    }

    private Result<Map<String, Object>> pageResult(
            List<Map<String, Object>> items,
            long total,
            int page,
            int size
    ) {

        return Result.success(
                Map.of(
                        "items", items,
                        "total", total,
                        "page", page,
                        "size", size
                )
        );
    }

    // PUBLIC AUCTION HISTORY

    @GetMapping("/history")
    public Result<Map<String, Object>> history(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size
    ) {

        validatePage(page, size);

        return pageResult(
                history.history(size, offset(page, size)),
                history.historyCount(),
                page,
                size
        );
    }

    // PERSONAL AUCTION HISTORY

    @GetMapping("/me/history")
    public Result<Map<String, Object>> myHistory(
            Principal principal,
            @RequestParam(defaultValue = "ALL") String filter,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size
    ) {

        long userId = identity.requireUserId(principal);

        validatePage(page, size);

        if (!Set.of(
                "ALL", "WON", "LOST", "PENDING"
        ).contains(filter)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid auction filter"
            );
        }

        return pageResult(
                history.myAuctions(
                        userId,
                        filter,
                        size,
                        offset(page, size)
                ),
                history.myAuctionCount(userId, filter),
                page,
                size
        );
    }

    // PERSONAL STATISTICS

    @GetMapping("/me/statistics")
    public Result<Map<String, Object>> statistics(
            Principal principal
    ) {

        long userId = identity.requireUserId(principal);

        return Result.success(
                history.statistics(userId)
        );
    }

    // PERSONAL BID HISTORY

    @GetMapping("/{id}/me/bids")
    public Result<Map<String, Object>> myBids(
            @PathVariable("id") long auctionId,
            Principal principal,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        long userId = identity.requireUserId(principal);

        validatePage(page, size);

        return pageResult(
                history.myBids(
                        auctionId,
                        userId,
                        size,
                        offset(page, size)
                ),
                history.myBidCount(auctionId, userId),
                page,
                size
        );
    }
}