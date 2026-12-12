package com.tetraxchange.chat.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "service-user")
public interface UserClient {

    // ==========================================
    // AUTHENTICATED USER PROFILE
    // ==========================================

    @GetMapping("/user/Me")
    Result<JsonNode> getMyProfile(
            @RequestHeader("Authorization") String authorization
    );

    // ==========================================
    // PUBLIC USER PROFILE
    // ==========================================

    @GetMapping("/user/Find/{id}")
    Result<JsonNode> getPublicProfile(
            @PathVariable("id") Long id
    );

    // ==========================================
    // LOAD BALANCING TEST
    // ==========================================

    @GetMapping("/user/port")
    Result<Integer> getPort();
}
