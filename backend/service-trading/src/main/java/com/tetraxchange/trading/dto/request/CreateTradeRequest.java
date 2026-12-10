package com.tetraxchange.trading.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreateTradeRequest {

    @NotNull
    @Positive
    private Long offeredProductId;

    @NotNull
    @Positive
    private Long requestedProductId;

    @Size(max = 500)
    private String message;

    public Long getOfferedProductId() {
        return offeredProductId;
    }

    public void setOfferedProductId(Long offeredProductId) {
        this.offeredProductId = offeredProductId;
    }

    public Long getRequestedProductId() {
        return requestedProductId;
    }

    public void setRequestedProductId(Long requestedProductId) {
        this.requestedProductId = requestedProductId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}