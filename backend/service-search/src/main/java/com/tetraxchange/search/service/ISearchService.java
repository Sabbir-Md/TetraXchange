package com.tetraxchange.search.service;

import com.fasterxml.jackson.databind.JsonNode;

public interface ISearchService {

    JsonNode searchProducts(String keyword, String category, int page, int size);
}