
package com.tetraxchange.admin.api;

import com.tetraxchange.admin.dto.AdminProductResponse;
import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.admin.service.AdminProductService;
import com.tetraxchange.common.Result;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping({
        "/products",
        "/admin/products"
})
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final AdminProductService productService;

    public AdminProductController(
            AdminProductService productService
    ) {

        this.productService = productService;
    }

    // ========================================
    // Administrative Request DTO
    // ========================================

    public record StatusRequest(

            @NotBlank(
                    message = "Reason is required"
            )

            @Size(
                    max = 400,
                    message = "Reason must not exceed 400 characters"
            )

            String reason

    ) {}

    // ========================================
    // List and Search Products
    // ========================================

    @GetMapping
    public Result<PageResponse<AdminProductResponse>> findAll(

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

            @PathVariable("id")
            Long id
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

            @PathVariable("id")
            Long id,

            @Valid
            @RequestBody
            StatusRequest request
    ) {

        return Result.success(

                productService.restrict(
                        id,
                        request.reason()
                )
        );
    }

    // ========================================
    // Restore Product
    // ========================================

    @PutMapping("/{id}/restore")
    public Result<AdminProductResponse> restore(

            @PathVariable("id")
            Long id,

            @Valid
            @RequestBody
            StatusRequest request
    ) {

        return Result.success(

                productService.restore(
                        id,
                        request.reason()
                )
        );
    }
}