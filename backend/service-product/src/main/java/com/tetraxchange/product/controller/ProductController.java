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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Resource
    private IProductService productService;

    @GetMapping({"/{id}", "/Find/{id}"})
    public Result<ProductResponse> findById(@PathVariable("id") long id) {
        return Result.success(productService.findById(id));
    }

    @GetMapping({"", "/FindAll"})
    public Result<PageResponse<ProductResponse>> findAll(
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {

        if (page < 1 || page > 10000 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "page must be 1–10000 and size must be 1–100"
            );
        }

        return Result.success(productService.findAll(keyword, category, page, size));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        return Result.success(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    public Result<ProductResponse> updateProduct(
            @PathVariable("id") long id,
            @Valid @RequestBody UpdateProductRequest request) {

        return Result.success(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable("id") long id) {
        productService.deleteProduct(id);
    }
}