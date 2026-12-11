package com.tetraxchange.auction.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class ProductClient {

    private static final int PAGE_SIZE = 100;

    private static final int MAX_PRODUCTS =
            10_000 * PAGE_SIZE;

    private final ProductFeignClient productFeignClient;

    public ProductClient(
            ProductFeignClient productFeignClient
    ) {
        this.productFeignClient = productFeignClient;
    }

    public Optional<Product> sample() {
        JsonNode firstPage = page(1);
        long total = firstPage.path("total").asLong(-1);
        if (total == 0 && firstPage.path("items").isEmpty()) {
            return Optional.empty();
        }
        if (total <= 0 || total > MAX_PRODUCTS) {
            throw new IllegalStateException("Product API supplied an invalid total");
        }

        // Sweep from a random offset, wrapping once; sold-out products are skipped.
        // This prevents today's auction from stalling because one random item is unavailable.
        int start = ThreadLocalRandom.current().nextInt((int) total);
        int lastPage = 1 + (int) ((total - 1) / PAGE_SIZE);
        int startPage = 1 + start / PAGE_SIZE;
        int startIndex = start % PAGE_SIZE;

        for (int n = startPage; n <= lastPage; n++) {
            JsonNode items = n == 1 ? firstPage.path("items") : page(n).path("items");
            for (int i = n == startPage ? startIndex : 0; i < items.size(); i++) {
                Optional<Product> product = eligible(items.path(i));
                if (product.isPresent()) return product;
            }
        }
        for (int n = 1; n <= startPage; n++) {
            JsonNode items = n == 1 ? firstPage.path("items") : page(n).path("items");
            int end = n == startPage ? Math.min(startIndex, items.size()) : items.size();
            for (int i = 0; i < end; i++) {
                Optional<Product> product = eligible(items.path(i));
                if (product.isPresent()) return product;
            }
        }
        return Optional.empty();
    }

    private Optional<Product> eligible(JsonNode item) {
        if (item.path("stock").asInt(0) <= 0) return Optional.empty();
        long id = item.path("id").asLong(0);
        long sellerId = item.path("sellerId").asLong(0);
        JsonNode price = item.path("price");
        if (id <= 0 || sellerId <= 0 || !price.isNumber()
                || price.decimalValue().signum() <= 0) return Optional.empty();
        return Optional.of(new Product(id, sellerId, price.decimalValue()));
    }

    private JsonNode page(int number) {

        Result<JsonNode> response =
                productFeignClient.getProducts(
                        number,
                        PAGE_SIZE
                );

        if (response == null
                || response.getCode() != 200
                || response.getData() == null
                || !response.getData()
                .path("items").isArray()) {

            throw new IllegalStateException(
                    "Product API returned an invalid catalog page"
            );
        }

        return response.getData();
    }

    public record Product(
            long id,
            long sellerId,
            BigDecimal price
    ) {
    }
}