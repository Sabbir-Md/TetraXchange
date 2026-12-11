package com.tetraxchange.product.client;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
@FeignClient(name="service-user", url="${USER_BASE_URL:}")
public interface UserProfileClient {
    @GetMapping("/user/Me")
    JsonNode me(@RequestHeader("Authorization") String authorization);
}
