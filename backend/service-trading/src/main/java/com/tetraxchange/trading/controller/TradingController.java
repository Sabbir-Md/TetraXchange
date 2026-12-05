package com.tetraxchange.trading.controller;

import com.tetraxchange.trading.dto.request.CreateTradeRequest;import com.tetraxchange.trading.dto.request.UpdateTradeRequest;import com.tetraxchange.trading.dto.response.TradeResponse;import com.tetraxchange.trading.service.ITradingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
public class TradingController {

    private final ITradingService tradingService;

    public TradingController(ITradingService tradingService) {
        this.tradingService = tradingService;
    }

    @PostMapping
    public ResponseEntity<?> createTrade(
            @Valid @RequestBody CreateTradeRequest request
    ) {

        try {
            TradeResponse response =
                    tradingService.createTrade(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<TradeResponse> getTradeById(
            @PathVariable Long id
    ) {

        TradeResponse response =
                tradingService.getTradeById(id);

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<TradeResponse>> getAllTrades() {

        return ResponseEntity.ok(
                tradingService.getAllTrades()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTrade(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTradeRequest request
    ) {

        try {
            TradeResponse response =
                    tradingService.updateTrade(id, request);

            if (response == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }
}