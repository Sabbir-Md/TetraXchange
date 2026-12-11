package com.tetraxchange.common;

import java.time.LocalDateTime;

public class Trade {

    private Long id;
    private Long requesterId;
    private Long recipientId;
    private Long offeredProductId;
    private Long requestedProductId;
    private String message;
    private String status;
    private Boolean requesterConfirmed;
    private Boolean recipientConfirmed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Trade() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(Long requesterId) {
        this.requesterId = requesterId;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getRequesterConfirmed() {
        return requesterConfirmed;
    }

    public void setRequesterConfirmed(Boolean requesterConfirmed) {
        this.requesterConfirmed = requesterConfirmed;
    }

    public Boolean getRecipientConfirmed() {
        return recipientConfirmed;
    }

    public void setRecipientConfirmed(Boolean recipientConfirmed) {
        this.recipientConfirmed = recipientConfirmed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}