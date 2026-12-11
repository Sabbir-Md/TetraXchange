
package com.tetraxchange.trading.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-product")
public interface ProductClient {

    @GetMapping("/product/Find/{id}")
    Result<JsonNode> getProductById(
            @PathVariable("id") Long id
    );
}
