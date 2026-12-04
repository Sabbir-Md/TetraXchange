package com.tetraxchange.notification.dto.request;

import lombok.Data;

@Data
public class CreateNotificationRequest {

    private Long userId;

    private String title;

    private String message;

    // Examples: ORDER, SYSTEM, PROMOTION
    private String type;
}