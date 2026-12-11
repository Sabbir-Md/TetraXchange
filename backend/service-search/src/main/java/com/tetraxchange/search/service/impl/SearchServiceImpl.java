package com.tetraxchange.search.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.search.service.ISearchService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tetraxchange.search.client.ProductCatalogClient;
import feign.FeignException;

@Service
public class SearchServiceImpl implements ISearchService {

    private final ProductCatalogClient products;

    public SearchServiceImpl(ProductCatalogClient products) {
        this.products = products;
    }

    @Override
    public JsonNode searchProducts(String keyword, String category, int page, int size) {
        JsonNode response;
        try {
            response = products.findAll(keyword, category == null ? "" : category, page, size);
        } catch (FeignException ex) {
            throw new ResponseStatusException(ex.status() < 0 || ex.status() >= 500 ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.BAD_GATEWAY, "Product service request failed", ex);
        }

        if (response == null || !response.path("data").path("items").isArray()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Product service returned an invalid response");
        }

        return response.get("data");
    }
}