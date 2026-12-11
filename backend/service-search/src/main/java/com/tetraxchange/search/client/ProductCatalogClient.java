package com.tetraxchange.search.client;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
@FeignClient(name="service-product", url="${PRODUCT_BASE_URL:}")
public interface ProductCatalogClient {
    @GetMapping("/product/FindAll")
    JsonNode findAll(@RequestParam("q") String keyword, @RequestParam("category") String category,
                     @RequestParam("page") int page, @RequestParam("size") int size);
}
