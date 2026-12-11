package com.tetraxchange.notification.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "service-user", contextId = "notificationAuthenticatedUser")
public interface UserClient {

    // Resolve authenticated user profile.
    @GetMapping("/user/Me")
    Result<JsonNode> getMyProfile(
            @RequestHeader("Authorization") String authorization
    );

    // Verify distributed load balancing.
    @GetMapping("/user/port")
    Result<Integer> getPort();
}
