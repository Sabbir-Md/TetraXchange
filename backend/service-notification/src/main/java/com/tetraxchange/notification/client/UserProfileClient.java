package com.tetraxchange.notification.client;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(name="service-user")
public interface UserProfileClient {
 @GetMapping("/user/Find/{id}") Map<String,Object> findPublicProfile(@PathVariable("id") Long id);
}