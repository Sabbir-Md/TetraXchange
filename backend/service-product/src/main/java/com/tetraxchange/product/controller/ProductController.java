package com.tetraxchange.product.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.product.dto.request.CreateProductRequest;
import com.tetraxchange.product.dto.request.UpdateProductRequest;
import com.tetraxchange.product.dto.response.PageResponse;
import com.tetraxchange.product.dto.response.ProductResponse;
import com.tetraxchange.product.service.IProductService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Resource
    private IProductService productService;

    // ========================================
    // Public Product Details
    // ========================================

    @GetMapping({"/{id}", "/Find/{id}"})
    public Result<ProductResponse> findById(
            @PathVariable("id") long id
    ) {

        return Result.success(
                productService.findById(id)
        );
    }

    // ========================================
    // Public Product Catalog
    // ========================================

    @GetMapping({"", "/FindAll"})
    public Result<PageResponse<ProductResponse>> findAll(

            @RequestParam(name = "q", required = false)
            String keyword,

            @RequestParam(name = "category", required = false)
            String category,

            @RequestParam(name = "page", defaultValue = "1")
            int page,

            @RequestParam(name = "size", defaultValue = "20")
            int size
    ) {

        validatePagination(page, size);

        return Result.success(
                productService.findAll(
                        keyword,
                        category,
                        page,
                        size
                )
        );
    }

    // ========================================
    // Authenticated Seller's Listings
    // ========================================

    @GetMapping("/MyListings")
    public Result<PageResponse<ProductResponse>> findMyListings(

            @AuthenticationPrincipal Jwt jwt,

            @RequestParam(name = "page", defaultValue = "1")
            int page,

            @RequestParam(name = "size", defaultValue = "20")
            int size
    ) {

        validatePagination(page, size);

        return Result.success(
                productService.findMyListings(
                        getAccessToken(jwt),
                        page,
                        size
                )
        );
    }

    // ========================================
    // Create Product
    // ========================================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<ProductResponse> createProduct(

            @Valid @RequestBody CreateProductRequest request,

            @AuthenticationPrincipal Jwt jwt
    ) {

        return Result.success(
                productService.createProduct(
                        request,
                        getAccessToken(jwt)
                )
        );
    }

    // ========================================
    // Update Own Product
    // ========================================

    @PutMapping("/{id}")
    public Result<ProductResponse> updateProduct(

            @PathVariable("id") long id,

            @Valid @RequestBody UpdateProductRequest request,

            @AuthenticationPrincipal Jwt jwt
    ) {

        return Result.success(
                productService.updateProduct(
                        id,
                        request,
                        getAccessToken(jwt)
                )
        );
    }

    // ========================================
    // Delete Own Product
    // ========================================

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(

            @PathVariable("id") long id,

            @AuthenticationPrincipal Jwt jwt
    ) {

        productService.deleteProduct(
                id,
                getAccessToken(jwt)
        );
    }

    // ========================================
    // Extract Authenticated Access Token
    // ========================================

    private String getAccessToken(Jwt jwt) {

        if (jwt == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        return jwt.getTokenValue();
    }

    // ========================================
    // Validate Pagination
    // ========================================

    private void validatePagination(int page, int size) {

        if (page < 1
                || page > 10000
                || size < 1
                || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "page must be 1-10000 and size must be 1-100"
            );
        }
    }
}