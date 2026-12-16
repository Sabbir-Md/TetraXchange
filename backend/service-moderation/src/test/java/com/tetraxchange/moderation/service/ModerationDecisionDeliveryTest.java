package com.tetraxchange.moderation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tetraxchange.moderation.client.MarketplaceTargetClients;
import com.tetraxchange.moderation.client.ModerationEnforcementClients;
import com.tetraxchange.moderation.entity.ModerationActionRecord;
import com.tetraxchange.moderation.entity.ModerationReportRecord;
import com.tetraxchange.moderation.mapper.ModerationActionRecordMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ModerationDecisionDeliveryTest {
    private final ModerationEnforcementClients.Users users=mock(ModerationEnforcementClients.Users.class);
    private final ModerationEnforcementClients.Identity identity=mock(ModerationEnforcementClients.Identity.class);
    private final ModerationEnforcementClients.Products products=mock(ModerationEnforcementClients.Products.class);
    private final MarketplaceTargetClients.Reviews reviews=mock(MarketplaceTargetClients.Reviews.class);
    private final ModerationEnforcementClients.Notifications notifications=mock(ModerationEnforcementClients.Notifications.class);
    private final ModerationActionRecordMapper actions=mock(ModerationActionRecordMapper.class);
    private final ObjectMapper json=new ObjectMapper();
    private final ModerationDecisionDelivery service=new ModerationDecisionDelivery(users,identity,products,reviews,notifications,actions,json);

    private ModerationReportRecord report(String type,String status) {
        var r=new ModerationReportRecord();
        r.setId(19L);r.setReporterId(7L);r.setTargetId(30L);r.setTargetType(type);
        r.setStatus(status);r.setResolution("Public result");r.setAdminNotes("Private notes");
        return r;
    }

    @Test void resolvedWithoutActionQueuesOnlyReporter() throws Exception {
        when(users.byIdentity("token",7L)).thenReturn(Map.of("code",200,"data",Map.of("id",44)));
        when(actions.insert(any(ModerationActionRecord.class))).thenReturn(1);
        service.prepare(report("USER","RESOLVED"),1L,"token","NONE");
        var capture=ArgumentCaptor.forClass(ModerationActionRecord.class);
        verify(actions).insert(capture.capture());
        var event=json.readTree(capture.getValue().getDetails());
        assertEquals(44,event.get("recipientUserId").asInt());
        assertEquals("MODERATION_REPORT",event.get("referenceType").asText());
        assertTrue(event.get("message").asText().contains("Public result"));
        assertFalse(event.toString().contains("Private notes"));
        verifyNoInteractions(identity,products,notifications);
    }

    @Test void suspensionUsesMappedAccountAndPrivateTargetNotice() throws Exception {
        when(users.byIdentity("token",7L)).thenReturn(Map.of("code",200,"data",Map.of("id",44)));
        when(users.byProfile("token",30L)).thenReturn(Map.of("code",200,"data",Map.of("id",30,"identityId",88)));
        when(identity.suspend("token",88L)).thenReturn(Map.of("code",200,"data",Map.of("id",88)));
        when(actions.insert(any(ModerationActionRecord.class))).thenReturn(1);
        service.prepare(report("USER","RESOLVED"),1L,"token","SUSPEND_USER");
        verify(identity).suspend("token",88L);
        var capture=ArgumentCaptor.forClass(ModerationActionRecord.class);
        verify(actions,times(3)).insert(capture.capture());
        var event=json.readTree(capture.getAllValues().get(1).getDetails());
        assertEquals(30,event.get("recipientUserId").asInt());
        assertEquals("MODERATION_ACTION",event.get("referenceType").asText());
        assertFalse(event.has("referenceId"));
        assertFalse(event.get("message").asText().contains("Public result"));
        assertFalse(event.get("message").asText().contains("Private notes"));
    }

    @Test void invalidActionDoesNotContactDownstreams() {
        assertThrows(ResponseStatusException.class,()->service.prepare(report("PRODUCT","RESOLVED"),1L,"token","SUSPEND_USER"));
        assertThrows(ResponseStatusException.class,()->service.prepare(report("USER","DISMISSED"),1L,"token","WARNING"));
        verifyNoInteractions(users,identity,products,reviews,notifications,actions);
    }
}
