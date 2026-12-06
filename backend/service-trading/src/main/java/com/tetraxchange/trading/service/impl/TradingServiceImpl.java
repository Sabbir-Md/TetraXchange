package com.tetraxchange.trading.service.impl;

import com.tetraxchange.common.Trade;
import com.tetraxchange.trading.dto.request.CreateTradeRequest;import com.tetraxchange.trading.dto.request.UpdateTradeRequest;import com.tetraxchange.trading.dto.response.TradeResponse;import com.tetraxchange.trading.mapper.TradeMapper;import com.tetraxchange.trading.service.ITradingService;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TradingServiceImpl implements ITradingService {

    private final TradeMapper tradeMapper;

    public TradingServiceImpl(TradeMapper tradeMapper) {
        this.tradeMapper = tradeMapper;
    }

    @Override
    public TradeResponse createTrade(CreateTradeRequest request) {

        if (request.getBuyerId().equals(request.getSellerId())) {
            throw new IllegalArgumentException(
                    "Buyer and seller cannot be the same user."
            );
        }

        LocalDateTime now = LocalDateTime.now();

        Trade trade = new Trade();

        trade.setProductId(request.getProductId());
        trade.setBuyerId(request.getBuyerId());
        trade.setSellerId(request.getSellerId());
        trade.setOfferedPrice(request.getOfferedPrice());
        trade.setMessage(request.getMessage());
        trade.setStatus("PENDING");
        trade.setCreatedAt(now);
        trade.setUpdatedAt(now);

        tradeMapper.insertTrade(trade);

        return convertToResponse(trade);
    }

    @Override
    public TradeResponse getTradeById(Long id) {

        Trade trade = tradeMapper.findById(id);

        if (trade == null) {
            return null;
        }

        return convertToResponse(trade);
    }

    @Override
    public List<TradeResponse> getAllTrades() {

        return tradeMapper.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public TradeResponse updateTrade(
            Long id,
            UpdateTradeRequest request
    ) {

        Trade trade = tradeMapper.findById(id);

        if (trade == null) {
            return null;
        }

        if (!"PENDING".equals(trade.getStatus())) {
            throw new IllegalStateException(
                    "Only pending trades can be updated."
            );
        }

        if (request.getOfferedPrice() != null) {
            trade.setOfferedPrice(request.getOfferedPrice());
        }

        if (request.getMessage() != null) {
            trade.setMessage(request.getMessage());
        }

        if (request.getStatus() != null) {
            trade.setStatus(request.getStatus());
        }

        trade.setUpdatedAt(LocalDateTime.now());

        tradeMapper.updateTrade(trade);

        return convertToResponse(trade);
    }

    private TradeResponse convertToResponse(Trade trade) {

        TradeResponse response = new TradeResponse();

        response.setId(trade.getId());
        response.setProductId(trade.getProductId());
        response.setBuyerId(trade.getBuyerId());
        response.setSellerId(trade.getSellerId());
        response.setOfferedPrice(trade.getOfferedPrice());
        response.setMessage(trade.getMessage());
        response.setStatus(trade.getStatus());
        response.setCreatedAt(trade.getCreatedAt());
        response.setUpdatedAt(trade.getUpdatedAt());

        return response;
    }
}
