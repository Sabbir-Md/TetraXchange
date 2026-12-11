package com.tetraxchange.moderation.controller;

import com.tetraxchange.moderation.dto.request.CreateReportRequest;
import com.tetraxchange.moderation.dto.request.UpdateReportRequest;
import com.tetraxchange.moderation.dto.response.ReportResponse;
import com.tetraxchange.common.ModerationReport;
import com.tetraxchange.moderation.service.IModerationService;
import com.tetraxchange.common.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/moderation")
public class ModerationController {

    @Resource
    private IModerationService moderationService;

    @PostMapping("/Create")
    public Result<ReportResponse> create(
            @RequestBody CreateReportRequest request) {

        ModerationReport report =
                moderationService.createReport(request);

        return Result.success(
                ReportResponse.from(report));
    }

    @GetMapping("/Find/{id}")
    public Result<ReportResponse> find(
            @PathVariable Long id) {

        ModerationReport report =
                moderationService.getById(id);

        if (report == null) {
            return Result.fail("Report not found");
        }

        return Result.success(
                ReportResponse.from(report));
    }

    @GetMapping("/FindAll")
    public Result<List<ReportResponse>> findAll() {

        List<ReportResponse> reports =
                moderationService.list()
                        .stream()
                        .map(ReportResponse::from)
                        .collect(Collectors.toList());

        return Result.success(reports);
    }

    @PutMapping("/Update/{id}")
    public Result<Boolean> update(
            @PathVariable Long id,
            @RequestBody UpdateReportRequest request) {

        boolean updated =
                moderationService.updateReport(id, request);

        return Result.success(updated);
    }
}