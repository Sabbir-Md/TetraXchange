package com.tetraxchange.trading.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateTradeRequest {

    @NotBlank
    @Pattern(
            regexp = "ACCEPTED|REJECTED|CANCELLED"
    )
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}