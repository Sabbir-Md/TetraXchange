package com.tetraxchange.moderation.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tetraxchange.moderation.client.AiModerationClient;
import com.tetraxchange.moderation.client.MarketplaceTargetClients;
import com.tetraxchange.moderation.entity.ModerationActionRecord;
import com.tetraxchange.moderation.entity.ModerationReportRecord;
import com.tetraxchange.moderation.mapper.ModerationActionRecordMapper;
import com.tetraxchange.moderation.mapper.ModerationReportRecordMapper;
import com.tetraxchange.moderation.service.ModerationDecisionDelivery;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ModerationControllerTest {
    private final ModerationReportRecordMapper reports = mock(ModerationReportRecordMapper.class);
    private final ModerationActionRecordMapper actions = mock(ModerationActionRecordMapper.class);
    private final MarketplaceTargetClients.Users users = mock(MarketplaceTargetClients.Users.class);
    private final MarketplaceTargetClients.Products products = mock(MarketplaceTargetClients.Products.class);
    private final MarketplaceTargetClients.Reviews reviews = mock(MarketplaceTargetClients.Reviews.class);
    private final ModerationDecisionDelivery delivery = mock(ModerationDecisionDelivery.class);
    private final ModerationController controller = new ModerationController(
            reports, actions, users, products, reviews, mock(AiModerationClient.class), delivery);
    private final Jwt admin = Jwt.withTokenValue("test").header("alg", "RS256").subject("42").build();

    private ModerationReportRecord stored(String status) {
        var report = new ModerationReportRecord();
        report.setId(1L);
        report.setStatus(status);
        report.setTargetType("PRODUCT");
        report.setTargetId(30L);
        when(reports.selectOne(any(LambdaQueryWrapper.class))).thenReturn(report);
        when(reports.updateById(report)).thenReturn(1);
        when(actions.insert(any(ModerationActionRecord.class))).thenReturn(1);
        return report;
    }

    @Test
    void startingReviewAssignsActingAdministrator() {
        var report = stored("PENDING");
        assertTrue(controller.status(admin, 1L, new ModerationController.StatusRequest("UNDER_REVIEW")).getData());
        assertEquals("UNDER_REVIEW", report.getStatus());
        assertEquals(42L, report.getAssignedAdminId());
    }

    @Test
    void legacyUnassignedReviewCanBeClaimed() {
        var report = stored("UNDER_REVIEW");
        assertTrue(controller.assign(admin, 1L).getData());
        assertEquals(42L, report.getAssignedAdminId());
    }

    @Test
    void closedReportCannotBeAssigned() {
        stored("DISMISSED");
        var error = assertThrows(ResponseStatusException.class, () -> controller.assign(admin, 1L));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(reports, never()).updateById(any(ModerationReportRecord.class));
    }

    @Test
    void dismissalRequiresDecisionInsteadOfBareStatusChange() {
        stored("UNDER_REVIEW");
        var error = assertThrows(ResponseStatusException.class, () ->
                controller.status(admin, 1L, new ModerationController.StatusRequest("DISMISSED")));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verifyNoInteractions(delivery);
    }

    @Test
    void errorEnvelopeCannotBeUsedToVerifyReportedTarget() {
        when(products.find(30L)).thenReturn(Map.of("code", 500, "msg", "not found"));
        assertThrows(ResponseStatusException.class, () -> controller.report(admin,
                new ModerationController.ReportRequest("PRODUCT", 30L, "SCAM", "Report description", null)));
        verify(reports, never()).insert(any(ModerationReportRecord.class));
    }

    @Test
    void decisionRecordsActingAdministratorForLegacyUnassignedReport() {
        var report = stored("UNDER_REVIEW");
        assertTrue(controller.decision(admin, 1L,
                new ModerationController.DecisionRequest(" Resolved ", " Notes ", "NONE", "RESOLVED")).getData());
        assertEquals("RESOLVED", report.getStatus());
        assertEquals("Resolved", report.getResolution());
        assertEquals(42L, report.getAssignedAdminId());
        verify(delivery).prepare(report, 42L, "Bearer test", "NONE");
    }
}
