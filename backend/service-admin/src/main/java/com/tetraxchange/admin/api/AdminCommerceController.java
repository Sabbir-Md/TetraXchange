package com.tetraxchange.admin.api;

import com.tetraxchange.admin.client.OrderAdminClient;
import com.tetraxchange.admin.client.AuctionAdminClient;
import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.admin.service.DownstreamResponseService;
import com.tetraxchange.common.Result;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping({"", "/admin"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommerceController {

    private final OrderAdminClient orders;
    private final AuctionAdminClient auctions;
    private final DownstreamResponseService responses;

    public AdminCommerceController(
            OrderAdminClient orders,
            AuctionAdminClient auctions,
            DownstreamResponseService responses
    ) {

        this.orders = orders;
        this.auctions = auctions;
        this.responses = responses;
    }

    // ========================================
    // Order Management
    // ========================================

    @GetMapping("/orders")
    public Result<PageResponse<Map<String, Object>>> orders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        validatePagination(page, size);

        return Result.success(
                responses.requireSuccess(
                        orders.findAll(status, page, size),
                        "service-order"
                )
        );
    }

    @GetMapping("/orders/{id}")
    public Result<Map<String, Object>> order(
            @PathVariable Long id
    ) {

        validateId(id);

        return Result.success(
                responses.requireSuccess(
                        orders.findById(id),
                        "service-order"
                )
        );
    }

    @GetMapping("/orders/statistics")
    public Result<Map<String, Object>> orderStatistics() {

        return Result.success(
                responses.requireSuccess(
                        orders.statistics(),
                        "service-order"
                )
        );
    }

    // ========================================
    // Auction Management
    // ========================================

    @GetMapping("/auctions")
    public Result<PageResponse<Map<String, Object>>> auctions(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        validatePagination(page, size);

        return Result.success(
                responses.requireSuccess(
                        auctions.findAll(status, page, size),
                        "service-auction"
                )
        );
    }

    @GetMapping("/auctions/{id}")
    public Result<Map<String, Object>> auction(
            @PathVariable Long id
    ) {

        validateId(id);

        return Result.success(
                responses.requireSuccess(
                        auctions.findById(id),
                        "service-auction"
                )
        );
    }

    @GetMapping("/auctions/statistics")
    public Result<Map<String, Object>> auctionStatistics() {

        return Result.success(
                responses.requireSuccess(
                        auctions.statistics(),
                        "service-auction"
                )
        );
    }

    @GetMapping("/auction-requests")
    public Result<List<Map<String,Object>>> auctionRequests() {
        return Result.success(responses.requireSuccess(auctions.requests(), "service-auction"));
    }

    @PostMapping("/auction-requests/{id}/approve")
    public Result<Map<String,Object>> approve(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        validateId(id);
        return Result.success(responses.requireSuccess(auctions.approve(id, body), "service-auction"));
    }

    @PostMapping("/auction-requests/{id}/reject")
    public Result<Map<String,Object>> reject(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        validateId(id);
        return Result.success(responses.requireSuccess(auctions.reject(id, body), "service-auction"));
    }

    @PostMapping("/auctions/{id}/cancel")
    public Result<Map<String,Object>> cancel(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        validateId(id);
        return Result.success(responses.requireSuccess(auctions.cancel(id, body), "service-auction"));
    }

    private void validatePagination(int page, int size) {

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination"
            );
        }
    }

    private void validateId(Long id) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid ID"
            );
        }
    }
}
