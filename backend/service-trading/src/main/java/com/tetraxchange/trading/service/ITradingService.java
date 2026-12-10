package com.tetraxchange.trading.service;

import com.tetraxchange.trading.dto.request.CreateTradeRequest;
import com.tetraxchange.trading.dto.response.TradeResponse;

import java.util.List;

public interface ITradingService {

    TradeResponse createTrade(
            Long requesterId,
            CreateTradeRequest request
    );

    TradeResponse getTradeById(
            Long id,
            Long userId
    );

    List<TradeResponse> getMyTrades(
            Long userId
    );

    List<TradeResponse> getIncomingTrades(
            Long userId
    );

    List<TradeResponse> getOutgoingTrades(
            Long userId
    );

    TradeResponse updateTradeStatus(
            Long id,
            Long userId,
            String status
    );

    TradeResponse confirmReceipt(
            Long id,
            Long userId
    );
}