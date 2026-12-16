
package com.tetraxchange.admin.api;

import com.tetraxchange.admin.audit.AdminAuditService;
import com.tetraxchange.admin.client.ModerationClient;
import com.tetraxchange.admin.service.DownstreamResponseService;
import com.tetraxchange.common.Result;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@RestController
@RequestMapping({
        "/moderation",
        "/admin/moderation"
})
@PreAuthorize("hasRole('ADMIN')")
public class AdminModerationController {

    private final ModerationClient moderation;
    private final DownstreamResponseService responses;
    private final AdminAuditService audit;

    public AdminModerationController(
            ModerationClient moderation,
            DownstreamResponseService responses,
            AdminAuditService audit
    ) {

        this.moderation = moderation;
        this.responses = responses;
        this.audit = audit;
    }

    public record StatusRequest(
            @NotBlank
            @Size(max = 40)
            String status
    ) {}

    public record DecisionRequest(
            @NotBlank
            @Size(max = 1000)
            String resolution,

            @NotBlank
            @Size(max = 400)
            String adminNotes,
            @Size(max = 40) String enforcement,
            @Size(max = 40) String outcome
    ) {}

    @GetMapping("/reports")
    public Result<Map<String, Object>> reports(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category
    ) {

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination"
            );
        }

        return Result.success(
                responses.requireSuccess(
                        moderation.reports(
                                page, size, status, category
                        ),
                        "service-moderation"
                )
        );
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {

        return Result.success(
                responses.requireSuccess(
                        moderation.summary(),
                        "service-moderation"
                )
        );
    }

    @PutMapping("/{id}/assign")
    public Result<Boolean> assign(
            @PathVariable("id") Long id
    ) {

        return Result.success(
                execute(
                        id,
                        "REPORT_ASSIGN",
                        "Assign moderation report",
                        () -> moderation.assign(id)
                )
        );
    }

    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody StatusRequest request
    ) {

        return Result.success(
                execute(
                        id,
                        "REPORT_STATUS_UPDATE",
                        request.status(),
                        () -> moderation.updateStatus(
                                id,
                                Map.of(
                                        "status",
                                        request.status()
                                )
                        )
                )
        );
    }

    @PostMapping("/{id}/decision")
    public Result<Boolean> decision(
            @PathVariable("id") Long id,
            @Valid @RequestBody DecisionRequest request
    ) {

        return Result.success(
                execute(
                        id,
                        "REPORT_DECISION",
                        request.adminNotes(),
                        () -> moderation.decision(
                                id,
                                Map.of(
                                        "resolution",
                                        request.resolution(),

                                        "adminNotes",
                                        request.adminNotes(),
                                        "enforcement", request.enforcement() == null ? "NONE" : request.enforcement(),
                                        "outcome", request.outcome() == null ? "RESOLVED" : request.outcome()
                                )
                        )
                )
        );
    }

    @GetMapping("/{id}/history")
    public Result<List<Map<String, Object>>> history(
            @PathVariable("id") Long id
    ) {

        return Result.success(
                responses.requireSuccess(
                        moderation.history(id),
                        "service-moderation"
                )
        );
    }

    private Boolean execute(
            Long id,
            String action,
            String description,
            Supplier<Result<Boolean>> operation
    ) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid report ID"
            );
        }

        audit.record(
                action,
                "service-moderation",
                "REPORT",
                id.toString(),
                description,
                "PENDING"
        );

        Boolean result;

        try {

            result = responses.requireSuccess(
                    operation.get(),
                    "service-moderation"
            );

        } catch (RuntimeException exception) {

            audit.record(
                    action,
                    "service-moderation",
                    "REPORT",
                    id.toString(),
                    "Operation outcome unconfirmed",
                    "PENDING"
            );

            throw exception;
        }

        audit.record(
                action,
                "service-moderation",
                "REPORT",
                id.toString(),
                description,
                Boolean.TRUE.equals(result)
                        ? "SUCCESS"
                        : "FAILURE"
        );

        if (!Boolean.TRUE.equals(result)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Moderation operation was not completed"
            );
        }
        return true;
    }
}
