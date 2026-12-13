
package com.tetraxchange.admin.client;

import com.tetraxchange.admin.dto.AdminProductResponse;
import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "service-product")
public interface ProductAdminClient {

    // ========================================
    // List and Search Products
    // ========================================

    @GetMapping("/product/admin/listings")
    Result<PageResponse<AdminProductResponse>> findAll(

            @RequestParam(
                    value = "keyword",
                    required = false
            )
            String keyword,

            @RequestParam(
                    value = "category",
                    required = false
            )
            String category,

            @RequestParam(
                    value = "sellerId",
                    required = false
            )
            Long sellerId,

            @RequestParam(
                    value = "status",
                    required = false
            )
            String status,

            @RequestParam("page")
            int page,

            @RequestParam("size")
            int size
    );

    // ========================================
    // Product Details
    // ========================================

    @GetMapping("/product/admin/listings/{id}")
    Result<AdminProductResponse> findById(

            @PathVariable("id")
            Long id
    );

    // ========================================
    // Product Statistics
    // ========================================

    @GetMapping("/product/admin/listings/statistics")
    Result<Map<String, Long>> statistics();

    // ========================================
    // Restrict Product
    // ========================================

    @PutMapping("/product/admin/listings/{id}/restrict")
    Result<AdminProductResponse> restrict(

            @PathVariable("id")
            Long id
    );

    // ========================================
    // Restore Product
    // ========================================

    @PutMapping("/product/admin/listings/{id}/restore")
    Result<AdminProductResponse> restore(

            @PathVariable("id")
            Long id
    );
}
