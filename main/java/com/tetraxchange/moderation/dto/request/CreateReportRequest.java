package com.tetraxchange.moderation.dto.request;

import lombok.Data;

@Data
public class CreateReportRequest {

    private Long reporterId;

    private String targetType;

    private Long targetId;

    private String reason;

    private String description;
}
