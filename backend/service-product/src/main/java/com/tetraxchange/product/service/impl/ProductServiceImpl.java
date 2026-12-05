package com.tetraxchange.product.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tetraxchange.product.dto.request.CreateProductRequest;
import com.tetraxchange.product.dto.request.UpdateProductRequest;
import com.tetraxchange.product.dto.response.PageResponse;
import com.tetraxchange.product.dto.response.ProductResponse;
import com.tetraxchange.product.entity.Product;
import com.tetraxchange.product.mapper.ProductMapper;
import com.tetraxchange.product.service.IProductService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductServiceImpl
        extends ServiceImpl<ProductMapper, Product>
        implements IProductService {

    @Override
    public ProductResponse findById(long id) {
        Product product = baseMapper.selectById(id);
        if (product == null) {
            throw productNotFound();
        }
        return toResponse(product);
    }

    @Override
    public PageResponse<ProductResponse> findAll(
            String keyword, String category, int page, int size) {

        var query = Wrappers.lambdaQuery(Product.class)
                .orderByDesc(Product::getId);

        if (category != null && !category.isBlank()) {
            query.eq(Product::getCategory, category.strip());
        }

        if (keyword != null && !keyword.isBlank()) {
            query.apply(
                    "(LOCATE({0}, name) > 0 OR LOCATE({0}, description) > 0)",
                    keyword.strip()
            );
        }

        Page<Product> result = baseMapper.selectPage(new Page<>(page, size), query);

        return new PageResponse<>(
                result.getRecords().stream().map(this::toResponse).toList(),
                result.getTotal(),
                page,
                size
        );
    }

    @Override
    public ProductResponse createProduct(CreateProductRequest request) {
        Product product = new Product();
        product.setSellerId(request.getSellerId());
        product.setName(request.getName().strip());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory().strip());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageId(request.getImageId());

        baseMapper.insert(product);
        return toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(long id, UpdateProductRequest request) {
        baseMapper.update(null, Wrappers.lambdaUpdate(Product.class)
                .eq(Product::getId, id)
                .set(Product::getName, request.getName().strip())
                .set(Product::getDescription, request.getDescription())
                .set(Product::getCategory, request.getCategory().strip())
                .set(Product::getPrice, request.getPrice())
                .set(Product::getStock, request.getStock())
                .set(Product::getImageId, request.getImageId()));

        return findById(id);
    }

    @Override
    public void deleteProduct(long id) {
        if (baseMapper.deleteById(id) == 0) {
            throw productNotFound();
        }
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSellerId(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getPrice(),
                product.getStock(),
                product.getImageId()
        );
    }

    private ResponseStatusException productNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
    }
}