
package com.tetraxchange.order.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CreateOrderRequest {

    @NotNull(message = "Product ID is required")
    @Positive(message = "Invalid product ID")
    private Long productId;

    @NotNull(message = "Delivery address is required")
    @Positive
    private Long addressId;

    public Long getAddressId() { return addressId; }
    public void setAddressId(Long addressId) { this.addressId = addressId; }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}
