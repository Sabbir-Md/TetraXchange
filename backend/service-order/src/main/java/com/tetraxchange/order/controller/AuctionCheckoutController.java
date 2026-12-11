package com.tetraxchange.order.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.order.service.AuthenticatedUserService;
import com.tetraxchange.order.service.AuctionCheckoutService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/orders/auction")
public class AuctionCheckoutController {
    private final AuthenticatedUserService users;
    private final AuctionCheckoutService checkout;

    public AuctionCheckoutController(AuthenticatedUserService users, AuctionCheckoutService checkout) {
        this.users = users;
        this.checkout = checkout;
    }

    public record CheckoutRequest(Long addressId) {}

    @PostMapping("/{id}/checkout")
    public Result<Map<String, Long>> checkout(@PathVariable("id") long id,
            @AuthenticationPrincipal Jwt jwt, @RequestBody CheckoutRequest request) {
        long buyer = users.resolveUserId(jwt);
        String address = users.resolveDeliveryAddress(jwt, request.addressId());
        return Result.success(Map.of("orderId", checkout.checkout(id, buyer, address)));
    }
}
