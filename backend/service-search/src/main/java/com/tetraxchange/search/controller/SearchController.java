package com.tetraxchange.search.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.tetraxchange.common.Result;
import com.tetraxchange.search.service.ISearchService;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/search")
public class SearchController {

    @Resource
    private ISearchService searchService;

    @GetMapping("/products")
    public Result<JsonNode> searchProducts(
            @RequestParam("q") String keyword,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {

        if (keyword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "q is required");
        }

        if (page < 1 || page > 10000 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "page must be 1–10000 and size must be 1–100");
        }

        return Result.success(searchService.searchProducts(keyword.strip(), category, page, size));
    }
}