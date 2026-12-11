package com.tetraxchange.search.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.search.service.ISearchService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Duration;

@Service
public class SearchServiceImpl implements ISearchService {

    private final RestTemplate restTemplate;
    private final String productBaseUrl;

    public SearchServiceImpl(
            RestTemplateBuilder builder,
            @Value("${product.base-url}") String productBaseUrl) {

        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(2))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
        this.productBaseUrl = productBaseUrl;
    }

    @Override
    public JsonNode searchProducts(String keyword, String category, int page, int size) {
        URI url = UriComponentsBuilder.fromUriString(productBaseUrl)
                .path("/product/FindAll")
                .queryParam("q", "{keyword}")
                .queryParam("category", "{category}")
                .queryParam("page", page)
                .queryParam("size", size)
                .encode()
                .buildAndExpand(keyword, category == null ? "" : category)
                .toUri();

        JsonNode response;
        try {
            response = restTemplate.getForObject(url, JsonNode.class);
        } catch (ResourceAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable", ex);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Product service request failed", ex);
        }

        if (response == null || !response.path("data").path("items").isArray()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Product service returned an invalid response");
        }

        return response.get("data");
    }
}