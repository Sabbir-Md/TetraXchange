
package com.tetraxchange.product.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.product.dto.response.AdminProductResponse;
import com.tetraxchange.product.service.AdminProductService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/product/admin/listings")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final AdminProductService productService;

    public AdminProductController(
            AdminProductService productService
    ) {

        this.productService = productService;
    }

    // ========================================
    // List Products
    // ========================================

    @GetMapping
    public Result<AdminProductService.ProductPage> findAll(

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            String category,

            @RequestParam(required = false)
            Long sellerId,

            @RequestParam(required = false)
            String status,

            @RequestParam(defaultValue = "1")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {

        return Result.success(
                productService.findAll(
                        keyword,
                        category,
                        sellerId,
                        status,
                        page,
                        size
                )
        );
    }

    // ========================================
    // Product Details
    // ========================================

    @GetMapping("/{id}")
    public Result<AdminProductResponse> findById(
            @PathVariable Long id
    ) {

        return Result.success(
                productService.findById(id)
        );
    }

    // ========================================
    // Product Statistics
    // ========================================

    @GetMapping("/statistics")
    public Result<Map<String, Long>> statistics() {

        return Result.success(
                productService.statistics()
        );
    }

    // ========================================
    // Restrict Product
    // ========================================

    @PutMapping("/{id}/restrict")
    public Result<AdminProductResponse> restrict(
            @PathVariable Long id
    ) {

        return Result.success(
                productService.restrict(id)
        );
    }

    // ========================================
    // Restore Product
    // ========================================

    @PutMapping("/{id}/restore")
    public Result<AdminProductResponse> restore(
            @PathVariable Long id
    ) {

        return Result.success(
                productService.restore(id)
        );
    }
}
