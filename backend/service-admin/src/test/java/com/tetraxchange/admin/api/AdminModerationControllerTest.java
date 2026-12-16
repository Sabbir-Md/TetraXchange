package com.tetraxchange.admin.api;

import com.tetraxchange.admin.audit.AdminAuditService;
import com.tetraxchange.admin.client.ModerationClient;
import com.tetraxchange.admin.service.DownstreamResponseService;
import com.tetraxchange.common.Result;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminModerationControllerTest {
    private final ModerationClient client = mock(ModerationClient.class);
    private final AdminAuditService audit = mock(AdminAuditService.class);
    private final AdminModerationController controller =
            new AdminModerationController(client, new DownstreamResponseService(), audit);

    @Test
    void successfulAssignmentReturnsTrue() {
        when(client.assign(1L)).thenReturn(Result.success(true));
        assertTrue(controller.assign(1L).getData());
        verify(audit).record("REPORT_ASSIGN", "service-moderation", "REPORT", "1",
                "Assign moderation report", "SUCCESS");
    }

    @Test
    void falseAssignmentIsNotReportedAsSuccess() {
        when(client.assign(1L)).thenReturn(Result.success(false));
        var error = assertThrows(ResponseStatusException.class, () -> controller.assign(1L));
        assertEquals(HttpStatus.BAD_GATEWAY, error.getStatusCode());
        verify(audit).record("REPORT_ASSIGN", "service-moderation", "REPORT", "1",
                "Assign moderation report", "FAILURE");
    }
}
