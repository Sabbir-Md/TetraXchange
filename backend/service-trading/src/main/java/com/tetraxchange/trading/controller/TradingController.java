package com.tetraxchange.trading.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.trading.dto.request.CreateTradeRequest;
import com.tetraxchange.trading.dto.request.UpdateTradeRequest;
import com.tetraxchange.trading.dto.response.TradeResponse;
import com.tetraxchange.trading.service.AuthenticatedUserService;
import com.tetraxchange.trading.service.ITradingService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/trades")
public class TradingController {

    @Resource
    private ITradingService tradingService;

    @Resource
    private AuthenticatedUserService authenticatedUserService;

    // CREATE TRADE

    @PostMapping
    public ResponseEntity<Result<TradeResponse>> createTrade(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateTradeRequest request
    ) {

        if (!"SELLER".equals(
                jwt.getClaimAsString("role"))) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only sellers can propose product exchanges."
            );
        }

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        TradeResponse response =
                tradingService.createTrade(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Result.success(response));
    }

    // GET MY TRADES

    @GetMapping({"", "/MyTrades"})
    public Result<List<TradeResponse>> getMyTrades(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                tradingService.getMyTrades(userId)
        );
    }

    // GET INCOMING TRADES

    @GetMapping("/Incoming")
    public Result<List<TradeResponse>> getIncomingTrades(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                tradingService.getIncomingTrades(userId)
        );
    }

    // GET OUTGOING TRADES

    @GetMapping("/Outgoing")
    public Result<List<TradeResponse>> getOutgoingTrades(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                tradingService.getOutgoingTrades(userId)
        );
    }

    // GET TRADE DETAILS

    @GetMapping({"/{id}", "/Find/{id}"})
    public Result<TradeResponse> getTradeById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                tradingService.getTradeById(id, userId)
        );
    }

    // UPDATE TRADE STATUS

    @PutMapping("/{id}/status")
    public Result<TradeResponse> updateTradeStatus(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTradeRequest request
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                tradingService.updateTradeStatus(
                        id,
                        userId,
                        request.getStatus()
                )
        );
    }

    // CONFIRM RECEIPT

    @PutMapping("/{id}/confirm")
    public Result<TradeResponse> confirmReceipt(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                tradingService.confirmReceipt(id, userId)
        );
    }
}