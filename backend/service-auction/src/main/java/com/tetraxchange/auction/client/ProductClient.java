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

        if (total == 0
                && firstPage.path("items").isEmpty()) {

            return Optional.empty();
        }

        if (total <= 0 || total > MAX_PRODUCTS) {

            throw new IllegalStateException(
                    "Product API must supply a correct total "
                            + "within its page limit"
            );
        }

        int offset = ThreadLocalRandom.current()
                .nextInt((int) total);

        JsonNode selectedPage = offset < PAGE_SIZE
                ? firstPage
                : page(1 + offset / PAGE_SIZE);

        JsonNode item = selectedPage.path("items")
                .path(offset % PAGE_SIZE);

        if (item.path("stock").asInt() <= 0) {

            return Optional.empty();
        }

        long id = item.path("id").asLong();

        long sellerId = item.path("sellerId").asLong();

        JsonNode price = item.path("price");

        if (id <= 0
                || sellerId <= 0
                || !price.isNumber()
                || price.decimalValue().signum() < 0) {

            throw new IllegalStateException(
                    "Product API returned invalid product data"
            );
        }

        return Optional.of(
                new Product(
                        id,
                        sellerId,
                        price.decimalValue()
                )
        );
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