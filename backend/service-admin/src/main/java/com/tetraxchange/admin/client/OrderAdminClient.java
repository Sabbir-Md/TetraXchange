
package com.tetraxchange.admin.client;

import com.tetraxchange.common.Result;
import com.tetraxchange.admin.dto.PageResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "service-order")
public interface OrderAdminClient {

    @GetMapping("/orders/admin")
    Result<PageResponse<Map<String, Object>>> findAll(
            @RequestParam(value = "status", required = false)
            String status,

            @RequestParam("page") int page,

            @RequestParam("size") int size
    );

    @GetMapping("/orders/admin/{id}")
    Result<Map<String, Object>> findById(
            @PathVariable("id") Long id
    );

    @GetMapping("/orders/admin/statistics")
    Result<Map<String, Object>> statistics();
}