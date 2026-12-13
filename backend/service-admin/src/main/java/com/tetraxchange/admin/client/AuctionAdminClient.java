package com.tetraxchange.admin.client;

import com.tetraxchange.common.Result;
import com.tetraxchange.admin.dto.PageResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@FeignClient(name = "service-auction")
public interface AuctionAdminClient {

    @GetMapping("/auctions/admin")
    Result<PageResponse<Map<String, Object>>> findAll(
            @RequestParam(value = "status", required = false)
            String status,

            @RequestParam("page") int page,

            @RequestParam("size") int size
    );

    @GetMapping("/auctions/admin/{id}")
    Result<Map<String, Object>> findById(
            @PathVariable("id") Long id
    );

    @GetMapping("/auctions/admin/statistics")
    Result<Map<String, Object>> statistics();
    @GetMapping("/auctions/requests/admin")
    Result<List<Map<String,Object>>> requests();

    @GetMapping("/auctions/requests/admin/statistics")
    Result<Map<String,Object>> requestStatistics();

    @PostMapping("/auctions/requests/{id}/approve")
    Result<Map<String,Object>> approve(@PathVariable("id") Long id, @RequestBody Map<String,Object> body);

    @PostMapping("/auctions/requests/{id}/reject")
    Result<Map<String,Object>> reject(@PathVariable("id") Long id, @RequestBody Map<String,Object> body);

    @PostMapping("/auctions/requests/auction/{id}/cancel")
    Result<Map<String,Object>> cancel(@PathVariable("id") Long id, @RequestBody Map<String,Object> body);
}
