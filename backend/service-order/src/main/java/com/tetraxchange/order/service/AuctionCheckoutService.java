package com.tetraxchange.order.service;

import com.tetraxchange.common.Order;
import com.tetraxchange.order.mapper.AuctionCheckoutMapper;
import com.tetraxchange.order.mapper.OrderMapper;
import com.tetraxchange.order.mapper.OrderTrackingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuctionCheckoutService {
    private final AuctionCheckoutMapper checkout;
    private final OrderMapper orders;
    private final OrderTrackingMapper tracking;

    public AuctionCheckoutService(AuctionCheckoutMapper checkout, OrderMapper orders, OrderTrackingMapper tracking) {
        this.checkout = checkout;
        this.orders = orders;
        this.tracking = tracking;
    }

    @Transactional
    public long checkout(long auctionId, long buyerId, String address) {
        var winner = checkout.lockWinner(auctionId);
        if (winner == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Auction winner unavailable");
        if (winner.winnerUserId() != buyerId || winner.sellerId() == buyerId)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the winner can checkout");
        Long existing = checkout.existingOrder(auctionId);
        if (existing != null) return existing;
        if (!"SETTLING".equals(winner.status()) || winner.expired())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Auction is not awaiting checkout");
        if (address == null || address.isBlank() || winner.highestAmount() == null || winner.highestAmount().signum() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid checkout details");
        if (!winner.stockReserved() && checkout.reserve(winner.productId(), winner.sellerId()) != 1)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Auction product unavailable");
        Order order = new Order();
        order.setProductId(winner.productId());
        order.setBuyerId(buyerId);
        order.setSellerId(winner.sellerId());
        order.setTotalPrice(winner.highestAmount());
        order.setDeliveryAddress(address);
        order.setStatus("PENDING");
        if (orders.insertOrder(order) != 1 || order.getId() == null
                || checkout.link(auctionId, order.getId()) != 1
                || checkout.settle(auctionId, order.getId().toString()) != 1
                || checkout.complete(auctionId) != 1)
            throw new IllegalStateException("Auction checkout transaction failed");
        tracking.record(order.getId(), "PENDING");
        return order.getId();
    }
}
