package com.tetraxchange.moderation.dto.request;

import lombok.Data;

@Data
public class UpdateReportRequest {

    private String status;

    private String adminNote;
}