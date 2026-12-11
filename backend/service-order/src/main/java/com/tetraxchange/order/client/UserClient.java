package com.tetraxchange.order.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "service-user")
public interface UserClient {

    // Resolve authenticated user profile.
    @GetMapping("/user/Me")
    Result<JsonNode> getMyProfile(
            @RequestHeader("Authorization") String authorization
    );

    @GetMapping("/user/addresses/{id}")
    Result<JsonNode> getAddress(
            @org.springframework.web.bind.annotation.PathVariable("id") Long id,
            @RequestHeader("Authorization") String authorization);

    // Verify distributed load balancing.
    @GetMapping("/user/port")
    Result<Integer> getPort();
}
