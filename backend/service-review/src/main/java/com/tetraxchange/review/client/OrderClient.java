package com.tetraxchange.review.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "service-order")
public interface OrderClient {

    // Retrieve an order belonging to the authenticated user.
    @GetMapping("/orders/Find/{id}")
    Result<JsonNode> getOrderById(

            @PathVariable("id")
            Long id,

            @RequestHeader("Authorization")
            String authorization
    );
}