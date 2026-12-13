
package com.tetraxchange.admin.dto;

import java.math.BigDecimal;

public record AdminProductResponse(

        Long id,

        Long sellerId,

        String name,

        String description,

        String category,

        BigDecimal price,

        Integer stock,

        String imageId,

        String listingStatus

) {}
