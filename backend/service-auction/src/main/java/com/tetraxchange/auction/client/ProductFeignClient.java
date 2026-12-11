package com.tetraxchange.auction.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "service-product")
public interface ProductFeignClient {

    @GetMapping("/product/FindAll")
    Result<JsonNode> getProducts(
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );
}