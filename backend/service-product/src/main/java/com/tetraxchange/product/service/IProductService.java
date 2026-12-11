package com.tetraxchange.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.product.dto.request.CreateProductRequest;
import com.tetraxchange.product.dto.request.UpdateProductRequest;
import com.tetraxchange.product.dto.response.PageResponse;
import com.tetraxchange.product.dto.response.ProductResponse;
import com.tetraxchange.product.entity.Product;

public interface IProductService extends IService<Product> {

    // Public product details
    ProductResponse findById(long id);

    // Public product catalog
    PageResponse<ProductResponse> findAll(
            String keyword,
            String category,
            int page,
            int size
    );

    // Authenticated seller's listings
    PageResponse<ProductResponse> findMyListings(
            String accessToken,
            int page,
            int size
    );

    // Create product for authenticated seller
    ProductResponse createProduct(
            CreateProductRequest request,
            String accessToken
    );

    // Update product owned by authenticated seller
    ProductResponse updateProduct(
            long id,
            UpdateProductRequest request,
            String accessToken
    );

    // Delete product owned by authenticated seller
    void deleteProduct(
            long id,
            String accessToken
    );
}