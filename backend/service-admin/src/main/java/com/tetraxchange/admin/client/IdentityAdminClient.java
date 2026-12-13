package com.tetraxchange.admin.client;

import com.tetraxchange.admin.dto.AdminUserResponse;
import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "service-identity")
public interface IdentityAdminClient {

    @GetMapping("/identity/admin/accounts")
    Result<PageResponse<AdminUserResponse>> findAll(

            @RequestParam(value = "keyword", required = false)
            String keyword,

            @RequestParam(value = "role", required = false)
            String role,

            @RequestParam(value = "active", required = false)
            Boolean active,

            @RequestParam("page")
            int page,

            @RequestParam("size")
            int size
    );

    @GetMapping("/identity/admin/accounts/{id}")
    Result<AdminUserResponse> findById(
            @PathVariable("id") Integer id
    );

    @GetMapping("/identity/admin/accounts/statistics")
    Result<Map<String, Long>> statistics();

    @PutMapping("/identity/admin/accounts/{id}/suspend")
    Result<AdminUserResponse> suspend(
            @PathVariable("id") Integer id
    );

    @PutMapping("/identity/admin/accounts/{id}/activate")
    Result<AdminUserResponse> activate(
            @PathVariable("id") Integer id
    );
}
