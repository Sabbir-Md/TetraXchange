
package com.tetraxchange.order.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Order;
import com.tetraxchange.common.Result;
import com.tetraxchange.order.client.ProductClient;
import com.tetraxchange.order.dto.request.CreateOrderRequest;
import com.tetraxchange.order.dto.response.OrderResponse;
import com.tetraxchange.order.mapper.OrderMapper;
import com.tetraxchange.order.service.IOrderService;
import feign.FeignException;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl implements IOrderService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private com.tetraxchange.order.mapper.AuctionCheckoutMapper auctionCheckout;

    @Resource
    private ProductClient productClient;

    @Resource
    private com.tetraxchange.order.mapper.OrderTrackingMapper tracking;

    @Override
    @Transactional
    public OrderResponse createOrder(
            Long buyerId,
            CreateOrderRequest request,
            String deliveryAddress
    ) {

        JsonNode product = findProduct(request.getProductId());

        JsonNode sellerNode = product.path("sellerId");
        JsonNode priceNode = product.path("price");
        JsonNode stockNode = product.path("stock");
        JsonNode idNode = product.path("id");

        if (!idNode.isIntegralNumber()
                || !idNode.canConvertToLong()
                || idNode.asLong() != request.getProductId()
                || !sellerNode.isIntegralNumber()
                || !sellerNode.canConvertToLong()
                || sellerNode.asLong() <= 0
                || !priceNode.isNumber()
                || !stockNode.isIntegralNumber()
                || !stockNode.canConvertToInt()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid product information"
            );
        }

        Long sellerId = sellerNode.asLong();
        BigDecimal price = priceNode.decimalValue();
        int stock = stockNode.asInt();

        if (buyerId.equals(sellerId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot purchase your own product"
            );
        }

        if (stock <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product is out of stock"
            );
        }

        if (price.signum() < 0
                || price.compareTo(
                new BigDecimal("9999999999.99")
        ) > 0
                || price.stripTrailingZeros().scale() > 2) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid product price"
            );
        }

        Order order = new Order();

        order.setDeliveryAddress(deliveryAddress);
        order.setTradeId(null);
        order.setProductId(request.getProductId());
        order.setBuyerId(buyerId);
        order.setSellerId(sellerId);
        order.setTotalPrice(price);
        order.setStatus("PENDING");

        if (orderMapper.insertOrder(order) != 1) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to create order"
            );
        }

        tracking.record(order.getId(), "PENDING");
        return convertToResponse(
                requireOrder(order.getId())
        );
    }

    @Override
    public OrderResponse getOrderById(Long id, Long userId) {

        Order order = requireOrder(id);

        verifyParticipant(order, userId);

        return convertToResponse(order);
    }

    @Override
    public List<OrderResponse> getMyOrders(Long userId) {

        return orderMapper.findByParticipant(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getPurchases(Long buyerId) {

        return orderMapper.findByBuyer(buyerId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getSales(Long sellerId) {

        return orderMapper.findBySeller(sellerId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(
            Long id,
            Long userId,
            String newStatus
    ) {

        Order order = requireOrder(id);

        verifyParticipant(order, userId);

        boolean isBuyer = userId.equals(order.getBuyerId());
        boolean isSeller = userId.equals(order.getSellerId());

        String currentStatus = order.getStatus();

        boolean allowed = switch (currentStatus) {

            case "PENDING" ->
                    (isSeller && "PROCESSING".equals(newStatus))
                            || ((isBuyer || isSeller)
                            && "CANCELLED".equals(newStatus));

            case "PROCESSING" ->
                    isSeller
                            && ("SHIPPED".equals(newStatus)
                            || "CANCELLED".equals(newStatus));

            case "SHIPPED" ->
                    isBuyer && "COMPLETED".equals(newStatus);

            default -> false;
        };

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This order status change is not permitted"
            );
        }

        int updated = orderMapper.updateStatus(
                id,
                currentStatus,
                newStatus
        );

        if (updated != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order status has changed. Please refresh."
            );
        }

        if ("CANCELLED".equals(newStatus)) auctionCheckout.restoreCancelledAuctionOrder(id);
        tracking.record(id, newStatus);
        return convertToResponse(requireOrder(id));
    }

    private JsonNode findProduct(Long productId) {

        Result<JsonNode> result;

        try {
            result = productClient.getProductById(productId);

        } catch (FeignException.NotFound exception) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            );

        } catch (FeignException exception) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Product Service is temporarily unavailable"
            );
        }

        if (result == null
                || result.getCode() != 200
                || result.getData() == null
                || !result.getData().isObject()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to retrieve product information"
            );
        }

        return result.getData();
    }

    private Order requireOrder(Long id) {

        Order order = orderMapper.findById(id);

        if (order == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
            );
        }

        return order;
    }

    private void verifyParticipant(Order order, Long userId) {

        if (!userId.equals(order.getBuyerId())
                && !userId.equals(order.getSellerId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this order"
            );
        }
    }

    private OrderResponse convertToResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setId(order.getId());
        response.setTradeId(order.getTradeId());
        response.setProductId(order.getProductId());
        response.setBuyerId(order.getBuyerId());
        response.setSellerId(order.getSellerId());
        response.setTotalPrice(order.getTotalPrice());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());

        return response;
    }
}
