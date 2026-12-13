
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
import com.tetraxchange.product.client.UserProfileClient;

import com.fasterxml.jackson.databind.JsonNode;

import feign.FeignException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductServiceImpl
        extends ServiceImpl<ProductMapper, Product>
        implements IProductService {

    private static final String ACTIVE = "ACTIVE";

    private final UserProfileClient users;

    public ProductServiceImpl(UserProfileClient users) {

        this.users = users;
    }

    // ========================================
    // Find Product by ID
    // ========================================

    @Override
    public ProductResponse findById(long id) {

        Product product = baseMapper.selectById(id);

        if (product == null
                || !ACTIVE.equals(
                product.getListingStatus()
        )) {

            throw productNotFound();
        }

        return toResponse(product);
    }

    // ========================================
    // Public Product Catalog
    // ========================================

    @Override
    public PageResponse<ProductResponse> findAll(
            String keyword,
            String category,
            int page,
            int size
    ) {

        validatePagination(page, size);

        var query = Wrappers.lambdaQuery(Product.class)

                .eq(Product::getListingStatus, ACTIVE)

                .orderByDesc(Product::getId);

        if (category != null && !category.isBlank()) {

            query.eq(
                    Product::getCategory,
                    category.strip()
            );
        }

        if (keyword != null && !keyword.isBlank()) {

            query.apply(
                    "(LOCATE({0}, name) > 0 OR LOCATE({0}, description) > 0)",
                    keyword.strip()
            );
        }

        Page<Product> result = baseMapper.selectPage(
                new Page<>(page, size),
                query
        );

        return new PageResponse<>(
                result.getRecords()
                        .stream()
                        .map(this::toResponse)
                        .toList(),
                result.getTotal(),
                page,
                size
        );
    }

    // ========================================
    // Find Authenticated Seller's Listings
    // ========================================

    @Override
    public PageResponse<ProductResponse> findMyListings(
            String accessToken,
            int page,
            int size
    ) {

        validatePagination(page, size);

        Long sellerId = resolveSellerId(accessToken);

        // Include both active and restricted listings
        // belonging to the authenticated seller.

        var query = Wrappers.lambdaQuery(Product.class)

                .eq(Product::getSellerId, sellerId)

                .orderByDesc(Product::getId);

        Page<Product> result = baseMapper.selectPage(
                new Page<>(page, size),
                query
        );

        return new PageResponse<>(
                result.getRecords()
                        .stream()
                        .map(this::toResponse)
                        .toList(),
                result.getTotal(),
                page,
                size
        );
    }

    // ========================================
    // Create Product
    // ========================================

    @Override
    public ProductResponse createProduct(
            CreateProductRequest request,
            String accessToken
    ) {

        Long sellerId = resolveSellerId(accessToken);

        Product product = new Product();

        product.setSellerId(sellerId);
        product.setName(request.getName().strip());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory().strip());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageId(request.getImageId());

        // New listings are active by default.
        product.setListingStatus(ACTIVE);

        int inserted = baseMapper.insert(product);

        if (inserted != 1) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to create product"
            );
        }

        return toResponse(product);
    }

    // ========================================
    // Update Product
    // ========================================

    @Override
    public ProductResponse updateProduct(
            long id,
            UpdateProductRequest request,
            String accessToken
    ) {

        Long sellerId = resolveSellerId(accessToken);

        Product existingProduct =
                verifyOwnership(id, sellerId);

        // Restricted products cannot be modified.
        requireActiveListing(
                existingProduct,
                "Restricted products cannot be updated"
        );

        int updated = baseMapper.update(
                null,
                Wrappers.lambdaUpdate(Product.class)

                        .eq(Product::getId, id)

                        .eq(Product::getSellerId, sellerId)

                        // Enforce listing status at database level.
                        .eq(Product::getListingStatus, ACTIVE)

                        .set(
                                Product::getName,
                                request.getName().strip()
                        )

                        .set(
                                Product::getDescription,
                                request.getDescription()
                        )

                        .set(
                                Product::getCategory,
                                request.getCategory().strip()
                        )

                        .set(
                                Product::getPrice,
                                request.getPrice()
                        )

                        .set(
                                Product::getStock,
                                request.getStock()
                        )

                        .set(
                                Product::getImageId,
                                request.getImageId()
                        )
        );

        if (updated != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product could not be updated"
            );
        }

        Product updatedProduct =
                verifyOwnership(id, sellerId);

        return toResponse(updatedProduct);
    }

    // ========================================
    // Delete Product
    // ========================================

    @Override
    public void deleteProduct(
            long id,
            String accessToken
    ) {

        Long sellerId = resolveSellerId(accessToken);

        Product product =
                verifyOwnership(id, sellerId);

        // Preserve restricted listings for investigation.
        requireActiveListing(
                product,
                "Restricted products cannot be deleted"
        );

        int deleted = baseMapper.delete(
                Wrappers.lambdaQuery(Product.class)

                        .eq(Product::getId, id)

                        .eq(Product::getSellerId, sellerId)

                        // Prevent deletion after concurrent restriction.
                        .eq(Product::getListingStatus, ACTIVE)
        );

        if (deleted != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product could not be deleted"
            );
        }
    }

    // ========================================
    // Resolve Authenticated Seller ID
    // ========================================

    private Long resolveSellerId(String accessToken) {

        if (accessToken == null || accessToken.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        try {

            JsonNode body =
                    users.me("Bearer " + accessToken);

            if (body == null
                    || body.path("code").asInt(-1) != 200) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid response from User Service"
                );
            }

            JsonNode idNode =
                    body.path("data").path("id");

            if (!idNode.isIntegralNumber()
                    || !idNode.canConvertToLong()
                    || idNode.asLong() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid user profile ID"
                );
            }

            return idNode.asLong();

        } catch (FeignException exception) {

            int status = exception.status();

            if (status == 401) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid or expired authentication"
                );
            }

            if (status == 403) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "User profile access denied"
                );
            }

            if (status == 404) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Create your user profile before managing products"
                );
            }

            throw new ResponseStatusException(
                    status < 0 || status >= 500
                            ? HttpStatus.SERVICE_UNAVAILABLE
                            : HttpStatus.BAD_GATEWAY,
                    "Unable to retrieve user profile"
            );
        }
    }

    // ========================================
    // Verify Product Ownership
    // ========================================

    private Product verifyOwnership(
            long productId,
            Long sellerId
    ) {

        if (productId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid product ID"
            );
        }

        Product product =
                baseMapper.selectById(productId);

        if (product == null) {

            throw productNotFound();
        }

        if (!sellerId.equals(product.getSellerId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own this product"
            );
        }

        return product;
    }

    // ========================================
    // Verify Active Listing
    // ========================================

    private void requireActiveListing(
            Product product,
            String message
    ) {

        if (!ACTIVE.equals(
                product.getListingStatus()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    message
            );
        }
    }

    // ========================================
    // Validate Pagination
    // ========================================

    private void validatePagination(
            int page,
            int size
    ) {

        if (page < 1
                || page > 10000
                || size < 1
                || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 1-10000 and size must be 1-100"
            );
        }
    }

    // ========================================
    // Convert Entity to Response DTO
    // ========================================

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

    // ========================================
    // Product Not Found Exception
    // ========================================

    private ResponseStatusException productNotFound() {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Product not found"
        );
    }
}