package com.tetraxchange.moderation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tetraxchange.moderation.dto.request.CreateReportRequest;
import com.tetraxchange.moderation.dto.request.UpdateReportRequest;
import com.tetraxchange.common.ModerationReport;
import com.tetraxchange.moderation.mapper.ModerationReportMapper;
import com.tetraxchange.moderation.service.IModerationService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ModerationServiceImpl
        extends ServiceImpl<ModerationReportMapper, ModerationReport>
        implements IModerationService {

    private static final List<String> TARGET_TYPES =
            Arrays.asList("USER", "PRODUCT", "OTHER");

    private static final List<String> STATUSES =
            Arrays.asList(
                    "PENDING",
                    "UNDER_REVIEW",
                    "RESOLVED",
                    "REJECTED"
            );

    @Override
    public ModerationReport createReport(
            CreateReportRequest request) {

        if (request.getReporterId() == null
                || request.getTargetId() == null) {
            throw new IllegalArgumentException(
                    "Reporter ID and target ID are required");
        }

        if (request.getTargetType() == null
                || !TARGET_TYPES.contains(
                request.getTargetType().toUpperCase())) {
            throw new IllegalArgumentException(
                    "Invalid target type");
        }

        if (request.getReason() == null
                || request.getReason().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Report reason is required");
        }

        ModerationReport report = new ModerationReport();

        report.setReporterId(request.getReporterId());
        report.setTargetType(
                request.getTargetType().toUpperCase());
        report.setTargetId(request.getTargetId());
        report.setReason(request.getReason());
        report.setDescription(request.getDescription());
        report.setStatus("PENDING");

        save(report);

        return getById(report.getId());
    }

    @Override
    public boolean updateReport(
            Long id,
            UpdateReportRequest request) {

        ModerationReport report = getById(id);

        if (report == null) {
            throw new IllegalArgumentException(
                    "Report not found");
        }

        if (request.getStatus() != null) {

            String status = request.getStatus().toUpperCase();

            if (!STATUSES.contains(status)) {
                throw new IllegalArgumentException(
                        "Invalid report status");
            }

            report.setStatus(status);
        }

        if (request.getAdminNote() != null) {
            report.setAdminNote(request.getAdminNote());
        }

        return updateById(report);
    }
}