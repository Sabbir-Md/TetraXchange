package com.tetraxchange.moderation.client;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
@FeignClient(name="service-ai",url="${AI_SERVICE_URL:}")
public interface AiModerationClient {
 @PostMapping("/ai/ModerateContent") Map<String,Object> moderate(@RequestHeader("Authorization") String authorization,@RequestBody Map<String,Object> request);
 @PostMapping("/ai/DetectScam") Map<String,Object> detectScam(@RequestHeader("Authorization") String authorization,@RequestBody Map<String,Object> request);
}