package com.tetraxchange.moderation.client;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
public final class MarketplaceTargetClients { private MarketplaceTargetClients(){}
 @FeignClient(name="service-user") public interface Users { @GetMapping("/user/Find/{id}") Map<String,Object> find(@PathVariable("id") Long id); }
 @FeignClient(name="service-product") public interface Products { @GetMapping("/product/Find/{id}") Map<String,Object> find(@PathVariable("id") Long id); }
 @FeignClient(name="service-review") public interface Reviews { @GetMapping("/reviews/Find/{id}") Map<String,Object> find(@PathVariable("id") Long id); }
}