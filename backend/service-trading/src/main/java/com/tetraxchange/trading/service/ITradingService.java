package com.tetraxchange.trading.service;

import com.tetraxchange.trading.dto.request.CreateTradeRequest;
import com.tetraxchange.trading.dto.request.UpdateTradeRequest;
import com.tetraxchange.trading.dto.response.TradeResponse;

import java.util.List;

public interface ITradingService {

    TradeResponse createTrade(CreateTradeRequest request);

    TradeResponse getTradeById(Long id);

    List<TradeResponse> getAllTrades();

    TradeResponse updateTrade(Long id, UpdateTradeRequest request);
}
