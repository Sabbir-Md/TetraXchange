
package com.tetraxchange.product.dto.response;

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
