package com.tetraxchange.moderation.dto.response;

import com.tetraxchange.common.ModerationReport;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReportResponse {

    private Long id;

    private Long reporterId;

    private String targetType;

    private Long targetId;

    private String reason;

    private String description;

    private String status;

    private String adminNote;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static ReportResponse from(
            ModerationReport report) {

        ReportResponse response = new ReportResponse();

        response.setId(report.getId());
        response.setReporterId(report.getReporterId());
        response.setTargetType(report.getTargetType());
        response.setTargetId(report.getTargetId());
        response.setReason(report.getReason());
        response.setDescription(report.getDescription());
        response.setStatus(report.getStatus());
        response.setAdminNote(report.getAdminNote());
        response.setCreatedAt(report.getCreatedAt());
        response.setUpdatedAt(report.getUpdatedAt());

        return response;
    }
}