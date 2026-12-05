package com.tetraxchange.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.product.dto.request.CreateProductRequest;
import com.tetraxchange.product.dto.request.UpdateProductRequest;
import com.tetraxchange.product.dto.response.PageResponse;
import com.tetraxchange.product.dto.response.ProductResponse;
import com.tetraxchange.product.entity.Product;

public interface IProductService extends IService<Product> {

    ProductResponse findById(long id);

    PageResponse<ProductResponse> findAll(String keyword, String category, int page, int size);

    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse updateProduct(long id, UpdateProductRequest request);

    void deleteProduct(long id);
}