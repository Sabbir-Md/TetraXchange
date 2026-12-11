
package com.tetraxchange.order.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.order.dto.request.CreateOrderRequest;
import com.tetraxchange.order.dto.request.UpdateOrderStatusRequest;
import com.tetraxchange.order.dto.response.OrderResponse;
import com.tetraxchange.order.service.AuthenticatedUserService;
import com.tetraxchange.order.service.IOrderService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Resource
    private IOrderService orderService;

    @Resource
    private AuthenticatedUserService authenticatedUserService;

    @Resource
    private com.tetraxchange.order.mapper.OrderTrackingMapper tracking;

    @GetMapping("/{id}/tracking")
    public Result<List<com.tetraxchange.order.mapper.OrderTrackingMapper.Event>> tracking(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        orderService.getOrderById(id, authenticatedUserService.resolveUserId(jwt));
        return Result.success(tracking.history(id));
    }

    @PostMapping
    public ResponseEntity<Result<OrderResponse>> createOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateOrderRequest request
    ) {

        String role = jwt.getClaimAsString("role");

        if (!"BUYER".equals(role) && !"SELLER".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This account cannot place orders"
            );
        }

        Long buyerId =
                authenticatedUserService.resolveUserId(jwt);

        OrderResponse order =
                orderService.createOrder(buyerId, request,
                        authenticatedUserService.resolveDeliveryAddress(jwt, request.getAddressId()));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Result.success(order));
    }

    @GetMapping({"", "/MyOrders"})
    public Result<List<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                orderService.getMyOrders(userId)
        );
    }

    @GetMapping("/Purchases")
    public Result<List<OrderResponse>> getPurchases(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                orderService.getPurchases(userId)
        );
    }

    @GetMapping("/Sales")
    public Result<List<OrderResponse>> getSales(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                orderService.getSales(userId)
        );
    }

    @GetMapping({"/{id}", "/Find/{id}"})
    public Result<OrderResponse> getOrderById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                orderService.getOrderById(id, userId)
        );
    }

    @PutMapping("/{id}/status")
    public Result<OrderResponse> updateOrderStatus(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {

        Long userId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                orderService.updateOrderStatus(
                        id,
                        userId,
                        request.getStatus()
                )
        );
    }
}
