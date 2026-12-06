package com.tetraxchange.ai.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AiRequest {

    private Long userId;

    private Long productId;

    private String title;

    private String description;

    private String category;

    private String condition;

    private BigDecimal price;

    private String text;

    private String context;

    private String targetLanguage;

    private String imageBase64;

    private String imageMimeType;

    private List<String> items;

    private List<BigDecimal> comparablePrices;
}