package com.tetraxchange.trading.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;
import com.tetraxchange.common.Trade;
import com.tetraxchange.trading.client.ProductClient;
import com.tetraxchange.trading.dto.request.CreateTradeRequest;
import com.tetraxchange.trading.dto.response.TradeResponse;
import com.tetraxchange.trading.mapper.TradeMapper;
import com.tetraxchange.trading.service.ITradingService;

import feign.FeignException;
import jakarta.annotation.Resource;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TradingServiceImpl implements ITradingService {

    @Resource
    private TradeMapper tradeMapper;

    @Resource
    private ProductClient productClient;

    // ==========================================
    // CREATE TRADE
    // ==========================================

    @Override
    @Transactional
    public TradeResponse createTrade(
            Long requesterId,
            CreateTradeRequest request
    ) {

        Long offeredProductId =
                request.getOfferedProductId();

        Long requestedProductId =
                request.getRequestedProductId();

        if (offeredProductId.equals(requestedProductId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot exchange a product for itself."
            );
        }

        JsonNode offeredProduct =
                findProduct(offeredProductId);

        JsonNode requestedProduct =
                findProduct(requestedProductId);

        Long offeredOwnerId =
                getProductOwner(offeredProduct);

        Long recipientId =
                getProductOwner(requestedProduct);

        if (!requesterId.equals(offeredOwnerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own the offered product."
            );
        }

        if (requesterId.equals(recipientId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot create a trade with yourself."
            );
        }

        validateStock(offeredProduct);
        validateStock(requestedProduct);

        Trade trade = new Trade();

        trade.setRequesterId(requesterId);
        trade.setRecipientId(recipientId);

        trade.setOfferedProductId(offeredProductId);
        trade.setRequestedProductId(requestedProductId);

        trade.setMessage(
                request.getMessage() == null
                        ? null
                        : request.getMessage().trim()
        );

        trade.setStatus("PENDING");
        trade.setRequesterConfirmed(false);
        trade.setRecipientConfirmed(false);

        try {

            if (tradeMapper.insertTrade(trade) != 1) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Unable to create trade."
                );
            }

        } catch (DuplicateKeyException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An active trade already exists "
                            + "between these products."
            );
        }

        return convertToResponse(
                requireTrade(trade.getId())
        );
    }

    // ==========================================
    // GET TRADE DETAILS
    // ==========================================

    @Override
    public TradeResponse getTradeById(
            Long id,
            Long userId
    ) {

        Trade trade = requireTrade(id);

        verifyParticipant(trade, userId);

        return convertToResponse(trade);
    }

    // ==========================================
    // LIST TRADES
    // ==========================================

    @Override
    public List<TradeResponse> getMyTrades(
            Long userId
    ) {

        return tradeMapper.findByParticipant(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public List<TradeResponse> getIncomingTrades(
            Long userId
    ) {

        return tradeMapper.findIncoming(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public List<TradeResponse> getOutgoingTrades(
            Long userId
    ) {

        return tradeMapper.findOutgoing(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ==========================================
    // ACCEPT, REJECT OR CANCEL TRADE
    // ==========================================

    @Override
    @Transactional
    public TradeResponse updateTradeStatus(
            Long id,
            Long userId,
            String newStatus
    ) {

        Trade trade = requireTrade(id);

        verifyParticipant(trade, userId);

        if (!"PENDING".equals(trade.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending trades can be updated."
            );
        }

        boolean isRequester =
                userId.equals(trade.getRequesterId());

        boolean isRecipient =
                userId.equals(trade.getRecipientId());

        boolean allowed = switch (newStatus) {

            case "ACCEPTED", "REJECTED" -> isRecipient;

            case "CANCELLED" -> isRequester;

            default -> false;
        };

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot perform this trade action."
            );
        }

        // Recheck ownership and availability
        // before accepting a trade.

        if ("ACCEPTED".equals(newStatus)) {

            JsonNode offeredProduct =
                    findProduct(
                            trade.getOfferedProductId()
                    );

            JsonNode requestedProduct =
                    findProduct(
                            trade.getRequestedProductId()
                    );

            if (!trade.getRequesterId().equals(
                    getProductOwner(offeredProduct))
                    || !trade.getRecipientId().equals(
                    getProductOwner(requestedProduct))) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Product ownership has changed."
                );
            }

            validateStock(offeredProduct);
            validateStock(requestedProduct);
        }

        int updated = tradeMapper.updateStatus(
                id,
                "PENDING",
                newStatus
        );

        if (updated != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Trade status has changed. Refresh and retry."
            );
        }

        return convertToResponse(requireTrade(id));
    }

    // ==========================================
    // CONFIRM RECEIPT
    // ==========================================

    @Override
    @Transactional
    public TradeResponse confirmReceipt(
            Long id,
            Long userId
    ) {

        Trade trade =
                tradeMapper.findByIdForUpdate(id);

        if (trade == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Trade not found."
            );
        }

        verifyParticipant(trade, userId);

        // Repeated confirmation after completion
        // returns the existing completed trade.

        if ("COMPLETED".equals(trade.getStatus())) {
            return convertToResponse(trade);
        }

        if (!"ACCEPTED".equals(trade.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only accepted trades can be confirmed."
            );
        }

        if (userId.equals(trade.getRequesterId())) {

            if (Boolean.TRUE.equals(
                    trade.getRequesterConfirmed())) {
                return convertToResponse(trade);
            }

            trade.setRequesterConfirmed(true);

        } else {

            if (Boolean.TRUE.equals(
                    trade.getRecipientConfirmed())) {
                return convertToResponse(trade);
            }

            trade.setRecipientConfirmed(true);
        }

        if (Boolean.TRUE.equals(
                trade.getRequesterConfirmed())
                && Boolean.TRUE.equals(
                trade.getRecipientConfirmed())) {

            trade.setStatus("COMPLETED");
        }

        if (tradeMapper.updateConfirmation(trade) != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to confirm trade receipt."
            );
        }

        return convertToResponse(requireTrade(id));
    }

    // ==========================================
    // PRODUCT SERVICE COMMUNICATION
    // ==========================================

    private JsonNode findProduct(Long productId) {

        Result<JsonNode> result;

        try {

            result = productClient.getProductById(productId);

        } catch (FeignException.NotFound e) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found."
            );

        } catch (FeignException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Product Service is unavailable."
            );
        }

        if (result == null
                || !Integer.valueOf(200).equals(result.getCode())
                || result.getData() == null
                || !result.getData().isObject()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response from Product Service."
            );
        }

        JsonNode product = result.getData();

        JsonNode id = product.path("id");

        if (!id.isIntegralNumber()
                || !id.canConvertToLong()
                || id.longValue() != productId.longValue()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid product identity."
            );
        }

        return product;
    }

    private Long getProductOwner(JsonNode product) {

        JsonNode sellerId = product.path("sellerId");

        if (!sellerId.isIntegralNumber()
                || !sellerId.canConvertToLong()
                || sellerId.longValue() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid product ownership information."
            );
        }

        return sellerId.longValue();
    }

    private void validateStock(JsonNode product) {

        JsonNode stock = product.path("stock");

        if (!stock.isIntegralNumber()
                || !stock.canConvertToInt()
                || stock.intValue() < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid product stock information."
            );
        }

        if (stock.intValue() == 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "One of the products is out of stock."
            );
        }
    }

    // ==========================================
    // AUTHORIZATION AND HELPERS
    // ==========================================

    private Trade requireTrade(Long id) {

        Trade trade = tradeMapper.findById(id);

        if (trade == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Trade not found."
            );
        }

        return trade;
    }

    private void verifyParticipant(
            Trade trade,
            Long userId
    ) {

        if (!userId.equals(trade.getRequesterId())
                && !userId.equals(trade.getRecipientId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a participant in this trade."
            );
        }
    }

    private TradeResponse convertToResponse(Trade trade) {

        TradeResponse response = new TradeResponse();

        response.setId(trade.getId());
        response.setRequesterId(trade.getRequesterId());
        response.setRecipientId(trade.getRecipientId());

        response.setOfferedProductId(
                trade.getOfferedProductId()
        );

        response.setRequestedProductId(
                trade.getRequestedProductId()
        );

        response.setMessage(trade.getMessage());
        response.setStatus(trade.getStatus());

        response.setRequesterConfirmed(
                trade.getRequesterConfirmed()
        );

        response.setRecipientConfirmed(
                trade.getRecipientConfirmed()
        );

        response.setCreatedAt(trade.getCreatedAt());
        response.setUpdatedAt(trade.getUpdatedAt());

        return response;
    }
}