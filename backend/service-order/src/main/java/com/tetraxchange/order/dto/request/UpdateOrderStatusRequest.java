
package com.tetraxchange.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateOrderStatusRequest {

    @NotBlank(message = "Order status is required")
    @Pattern(
            regexp = "PROCESSING|SHIPPED|COMPLETED|CANCELLED",
            message = "Invalid order status"
    )
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
