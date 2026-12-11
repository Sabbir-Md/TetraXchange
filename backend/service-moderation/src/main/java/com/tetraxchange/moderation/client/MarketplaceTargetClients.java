package com.tetraxchange.moderation.client;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
public final class MarketplaceTargetClients { private MarketplaceTargetClients(){} 
 @FeignClient(name="service-user",url="${USER_SERVICE_URL:}") public interface Users { @GetMapping("/user/Find/{id}") Map<String,Object> find(@PathVariable("id") Long id); }
 @FeignClient(name="service-product",url="${PRODUCT_SERVICE_URL:}") public interface Products { @GetMapping("/product/Find/{id}") Map<String,Object> find(@PathVariable("id") Long id); }
 @FeignClient(name="service-review",url="${REVIEW_SERVICE_URL:}") public interface Reviews { @GetMapping("/reviews/Find/{id}") Map<String,Object> find(@PathVariable("id") Long id); }
}