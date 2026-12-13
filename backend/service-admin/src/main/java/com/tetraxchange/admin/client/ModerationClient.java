
package com.tetraxchange.admin.client;

import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "service-moderation")
public interface ModerationClient {

    @GetMapping("/moderation/Admin/Reports")
    Result<Map<String, Object>> reports(
            @RequestParam("page") long page,
            @RequestParam("size") long size,
            @RequestParam(value = "status", required = false)
            String status,
            @RequestParam(value = "category", required = false)
            String category
    );

    @GetMapping("/moderation/Admin/Summary")
    Result<Map<String, Object>> summary();

    @PutMapping("/moderation/Admin/{id}/assign")
    Result<Boolean> assign(
            @PathVariable("id") Long id
    );

    @PutMapping("/moderation/Admin/{id}/status")
    Result<Boolean> updateStatus(
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> request
    );

    @PostMapping("/moderation/Admin/{id}/decision")
    Result<Boolean> decision(
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> request
    );

    @GetMapping("/moderation/Admin/{id}/History")
    Result<List<Map<String, Object>>> history(
            @PathVariable("id") Long id
    );
}