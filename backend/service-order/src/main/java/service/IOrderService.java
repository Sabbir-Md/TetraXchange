
package com.tetraxchange.order.service;

import com.tetraxchange.order.dto.request.CreateOrderRequest;
import com.tetraxchange.order.dto.response.OrderResponse;

import java.util.List;

public interface IOrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrderById(Long id);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(Long id, String status);
}
