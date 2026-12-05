
package com.tetraxchange.order.service.impl;

import com.tetraxchange.common.Order;
import com.tetraxchange.order.dto.request.CreateOrderRequest;
import com.tetraxchange.order.dto.response.OrderResponse;
import com.tetraxchange.order.mapper.OrderMapper;
import com.tetraxchange.order.service.IOrderService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderServiceImpl implements IOrderService {

    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {

        if (request.getBuyerId().equals(request.getSellerId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Buyer and seller cannot be the same"
            );
        }

        if (orderMapper.existsByTradeId(request.getTradeId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An order already exists for this trade"
            );
        }

        Order order = new Order();

        order.setTradeId(request.getTradeId());
        order.setProductId(request.getProductId());
        order.setBuyerId(request.getBuyerId());
        order.setSellerId(request.getSellerId());
        order.setTotalPrice(request.getTotalPrice());
        order.setStatus("PENDING");

        orderMapper.insertOrder(order);

        return convertToResponse(orderMapper.findById(order.getId()));
    }

    @Override
    public OrderResponse getOrderById(Long id) {

        Order order = orderMapper.findById(id);

        if (order == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
            );
        }

        return convertToResponse(order);
    }

    @Override
    public List<OrderResponse> getAllOrders() {

        return orderMapper.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public OrderResponse updateOrderStatus(Long id, String newStatus) {

        Order order = orderMapper.findById(id);

        if (order == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
            );
        }

        String currentStatus = order.getStatus();

        boolean validTransition =
                (currentStatus.equals("PENDING") &&
                        (newStatus.equals("PROCESSING") ||
                                newStatus.equals("CANCELLED"))) ||

                        (currentStatus.equals("PROCESSING") &&
                                (newStatus.equals("SHIPPED") ||
                                        newStatus.equals("CANCELLED"))) ||

                        (currentStatus.equals("SHIPPED") &&
                                newStatus.equals("COMPLETED"));

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition: "
                            + currentStatus + " to " + newStatus
            );
        }

        orderMapper.updateStatus(id, newStatus);

        return convertToResponse(orderMapper.findById(id));
    }

    private OrderResponse convertToResponse(Order order) {

        OrderResponse response = new OrderResponse();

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
