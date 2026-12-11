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

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductServiceImpl
        extends ServiceImpl<ProductMapper, Product>
        implements IProductService {

    @Value("${user.base-url}")
    private String userBaseUrl;

    private final RestTemplate restTemplate;

    public ProductServiceImpl() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);

        this.restTemplate = new RestTemplate(factory);
    }

    // ========================================
    // Find Product by ID
    // ========================================

    @Override
    public ProductResponse findById(long id) {

        Product product = baseMapper.selectById(id);

        if (product == null) {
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

        var query = Wrappers.lambdaQuery(Product.class)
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

        Long sellerId = resolveSellerId(accessToken);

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

        baseMapper.insert(product);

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

        verifyOwnership(id, sellerId);

        baseMapper.update(
                null,
                Wrappers.lambdaUpdate(Product.class)

                        .eq(Product::getId, id)
                        .eq(Product::getSellerId, sellerId)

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

        return toResponse(
                verifyOwnership(id, sellerId)
        );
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

        verifyOwnership(id, sellerId);

        int deleted = baseMapper.delete(
                Wrappers.lambdaQuery(Product.class)
                        .eq(Product::getId, id)
                        .eq(Product::getSellerId, sellerId)
        );

        if (deleted == 0) {
            throw productNotFound();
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

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request =
                new HttpEntity<>(headers);

        try {

            String url = userBaseUrl.replaceAll("/+$", "")
                    + "/user/Me";

            ResponseEntity<JsonNode> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            request,
                            JsonNode.class
                    );

            JsonNode body = response.getBody();

            if (body == null
                    || body.path("code").asInt(-1) != 200) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid response from User Service"
                );
            }

            JsonNode idNode = body.path("data").path("id");

            if (!idNode.isIntegralNumber()
                    || !idNode.canConvertToLong()
                    || idNode.asLong() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid user profile ID"
                );
            }

            return idNode.asLong();

        } catch (HttpClientErrorException exception) {

            int status = exception.getStatusCode().value();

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
                    HttpStatus.BAD_GATEWAY,
                    "Unable to retrieve user profile"
            );

        } catch (RestClientException exception) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User Service is temporarily unavailable"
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

        Product product = baseMapper.selectById(productId);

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