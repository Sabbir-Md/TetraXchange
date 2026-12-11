package com.tetraxchange.moderation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.moderation.dto.request.CreateReportRequest;
import com.tetraxchange.moderation.dto.request.UpdateReportRequest;
import com.tetraxchange.common.ModerationReport;

public interface IModerationService
        extends IService<ModerationReport> {

    ModerationReport createReport(
            CreateReportRequest request);

    boolean updateReport(
            Long id,
            UpdateReportRequest request);
}