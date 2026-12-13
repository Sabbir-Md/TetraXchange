
package com.tetraxchange.order.controller;

import com.tetraxchange.common.Order;
import com.tetraxchange.common.Result;
import com.tetraxchange.order.mapper.OrderMapper;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Locale;

@RestController
@RequestMapping("/orders/admin")
public class AdminOrderController {

    private final OrderMapper mapper;

    public AdminOrderController(OrderMapper mapper) {
        this.mapper = mapper;
    }

    public record OrderPage(
            List<Order> items,
            int page,
            int size,
            long totalElements
    ) {}

    @GetMapping
    public Result<OrderPage> findAll(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination"
            );
        }

        if (status != null) {

            status = status.strip()
                    .toUpperCase(Locale.ROOT);

            if (status.isEmpty()) {
                status = null;
            } else if (status.length() > 40) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid status"
                );
            }
        }

        long offset = (long) (page - 1) * size;

        List<Order> items = mapper.findAdminOrders(
                status, size, offset
        );

        long total = mapper.countAdminOrders(status);

        return Result.success(
                new OrderPage(items, page, size, total)
        );
    }

    @GetMapping("/{id}")
    public Result<Order> findById(
            @PathVariable Long id
    ) {

        Order order = mapper.findById(id);

        if (order == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
            );
        }

        // Avoid exposing private delivery addresses
        // in the general administration interface.
        order.setDeliveryAddress(null);

        return Result.success(order);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {

        return Result.success(
                Map.of(
                        "totalOrders",
                        mapper.countAdminOrders(null),

                        "byStatus",
                        mapper.adminStatistics()
                )
        );
    }
}
