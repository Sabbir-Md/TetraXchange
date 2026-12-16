package com.tetraxchange.moderation.client;

import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

public final class ModerationEnforcementClients {
    private ModerationEnforcementClients() {}

    @FeignClient(name="service-user", contextId="moderationUserMapping")
    public interface Users {
        @GetMapping("/user/internal/admin/identity/{id}")
        Map<String,Object> byIdentity(@RequestHeader("Authorization") String token, @PathVariable("id") Long id);
        @GetMapping("/user/internal/admin/profile/{id}")
        Map<String,Object> byProfile(@RequestHeader("Authorization") String token, @PathVariable("id") Long id);
    }

    @FeignClient(name="service-identity", contextId="moderationIdentity")
    public interface Identity {
        @PutMapping("/identity/admin/accounts/{id}/suspend")
        Map<String,Object> suspend(@RequestHeader("Authorization") String token, @PathVariable("id") Long id);
    }

    @FeignClient(name="service-product", contextId="moderationProductAdmin")
    public interface Products {
        @GetMapping("/product/admin/listings/{id}")
        Map<String,Object> find(@RequestHeader("Authorization") String token, @PathVariable("id") Long id);
        @PutMapping("/product/admin/listings/{id}/restrict")
        Map<String,Object> restrict(@RequestHeader("Authorization") String token, @PathVariable("id") Long id);
    }

    @FeignClient(name="service-notification", contextId="moderationNotification")
    public interface Notifications {
        @PostMapping("/notifications/internal/events")
        Map<String,Object> send(@RequestHeader("X-Internal-Service-Key") String key, @RequestBody Map<String,Object> event);
    }
}
