
package com.tetraxchange.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tetraxchange.product.dto.response.AdminProductResponse;
import com.tetraxchange.product.entity.Product;
import com.tetraxchange.product.mapper.ProductMapper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AdminProductService {

    private static final String ACTIVE = "ACTIVE";

    private static final String RESTRICTED = "RESTRICTED";

    private static final Set<String> VALID_STATUSES =
            Set.of(ACTIVE, RESTRICTED);

    private final ProductMapper productMapper;

    public AdminProductService(
            ProductMapper productMapper
    ) {
        this.productMapper = productMapper;
    }

    public record ProductPage(

            List<AdminProductResponse> items,

            int page,

            int size,

            long totalElements,

            long totalPages

    ) {}

    // ========================================
    // List and Search Products
    // ========================================

    @Transactional(readOnly = true)
    public ProductPage findAll(
            String keyword,
            String category,
            Long sellerId,
            String status,
            int page,
            int size
    ) {

        validatePagination(page, size);

        if (keyword != null && keyword.length() > 200) {

            throw badRequest("Search keyword is too long");
        }

        if (category != null && category.length() > 100) {

            throw badRequest("Category is too long");
        }

        if (sellerId != null && sellerId <= 0) {

            throw badRequest("Invalid seller ID");
        }

        LambdaQueryWrapper<Product> query =
                new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isBlank()) {

            String search = keyword.strip();

            query.and(condition -> condition
                    .like(Product::getName, search)
                    .or()
                    .like(Product::getDescription, search));
        }

        if (category != null && !category.isBlank()) {

            query.eq(
                    Product::getCategory,
                    category.strip()
            );
        }

        if (sellerId != null) {

            query.eq(
                    Product::getSellerId,
                    sellerId
            );
        }

        if (status != null && !status.isBlank()) {

            String normalizedStatus =
                    status.strip().toUpperCase(Locale.ROOT);

            if (!VALID_STATUSES.contains(normalizedStatus)) {

                throw badRequest("Invalid listing status");
            }

            query.eq(
                    Product::getListingStatus,
                    normalizedStatus
            );
        }

        long total = productMapper.selectCount(query);

        long offset = (long) (page - 1) * size;

        query.orderByDesc(Product::getId)
                .last("LIMIT " + size + " OFFSET " + offset);

        List<AdminProductResponse> products =
                productMapper.selectList(query)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return new ProductPage(
                products,
                page,
                size,
                total,
                (total + size - 1) / size
        );
    }

    // ========================================
    // Product Details
    // ========================================

    @Transactional(readOnly = true)
    public AdminProductResponse findById(Long id) {

        return toResponse(requireProduct(id));
    }

    // ========================================
    // Product Statistics
    // ========================================

    @Transactional(readOnly = true)
    public Map<String, Long> statistics() {

        Map<String, Long> result =
                new LinkedHashMap<>();

        result.put(
                "totalProducts",
                productMapper.selectCount(
                        new LambdaQueryWrapper<>()
                )
        );

        result.put(
                "activeProducts",
                countByStatus(ACTIVE)
        );

        result.put(
                "restrictedProducts",
                countByStatus(RESTRICTED)
        );

        result.put(
                "outOfStockProducts",
                productMapper.selectCount(
                        new LambdaQueryWrapper<Product>()
                                .eq(Product::getStock, 0)
                )
        );

        result.put(
                "availableProducts",
                productMapper.selectCount(
                        new LambdaQueryWrapper<Product>()
                                .eq(
                                        Product::getListingStatus,
                                        ACTIVE
                                )
                                .gt(Product::getStock, 0)
                )
        );

        return result;
    }

    // ========================================
    // Restrict Product
    // ========================================

    @Transactional
    public AdminProductResponse restrict(Long id) {

        return updateStatus(id, RESTRICTED);
    }

    // ========================================
    // Restore Product
    // ========================================

    @Transactional
    public AdminProductResponse restore(Long id) {

        return updateStatus(id, ACTIVE);
    }

    // ========================================
    // Update Listing Status
    // ========================================

    private AdminProductResponse updateStatus(
            Long id,
            String status
    ) {

        Product product = requireProduct(id);

        if (status.equals(product.getListingStatus())) {

            return toResponse(product);
        }

        int updated = productMapper.update(
                null,
                new LambdaUpdateWrapper<Product>()

                        .eq(Product::getId, id)

                        .eq(
                                Product::getListingStatus,
                                product.getListingStatus()
                        )

                        .set(
                                Product::getListingStatus,
                                status
                        )
        );

        if (updated != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product status changed concurrently"
            );
        }

        return toResponse(requireProduct(id));
    }

    // ========================================
    // Helper Methods
    // ========================================

    private Product requireProduct(Long id) {

        if (id == null || id <= 0) {

            throw badRequest("Invalid product ID");
        }

        Product product = productMapper.selectById(id);

        if (product == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            );
        }

        return product;
    }

    private long countByStatus(String status) {

        return productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .eq(
                                Product::getListingStatus,
                                status
                        )
        );
    }

    private void validatePagination(int page, int size) {

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {

            throw badRequest(
                    "Page must be 1-10000 and size must be 1-100"
            );
        }
    }

    private ResponseStatusException badRequest(
            String message
    ) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    private AdminProductResponse toResponse(
            Product product
    ) {

        return new AdminProductResponse(
                product.getId(),
                product.getSellerId(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getPrice(),
                product.getStock(),
                product.getImageId(),
                product.getListingStatus()
        );
    }
}
