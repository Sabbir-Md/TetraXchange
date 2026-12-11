
package com.tetraxchange.order.service;

import com.tetraxchange.order.dto.request.CreateOrderRequest;
import com.tetraxchange.order.dto.response.OrderResponse;

import java.util.List;

public interface IOrderService {

    OrderResponse createOrder(
            Long buyerId,
            CreateOrderRequest request,
            String deliveryAddress
    );

    OrderResponse getOrderById(Long id, Long userId);

    List<OrderResponse> getMyOrders(Long userId);

    List<OrderResponse> getPurchases(Long buyerId);

    List<OrderResponse> getSales(Long sellerId);

    OrderResponse updateOrderStatus(
            Long id,
            Long userId,
            String status
    );
}
