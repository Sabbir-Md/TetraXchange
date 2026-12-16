package com.tetraxchange.moderation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tetraxchange.moderation.client.ModerationEnforcementClients;
import com.tetraxchange.moderation.client.MarketplaceTargetClients;
import com.tetraxchange.moderation.entity.ModerationActionRecord;
import com.tetraxchange.moderation.entity.ModerationReportRecord;
import com.tetraxchange.moderation.mapper.ModerationActionRecordMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ModerationDecisionDelivery {
    private static final Logger log = LoggerFactory.getLogger(ModerationDecisionDelivery.class);
    private final ModerationEnforcementClients.Users users;
    private final ModerationEnforcementClients.Identity identity;
    private final ModerationEnforcementClients.Products products;
    private final MarketplaceTargetClients.Reviews reviews;
    private final ModerationEnforcementClients.Notifications notifications;
    private final ModerationActionRecordMapper actions;
    private final ObjectMapper json;

    @Value("${notification.internal.shared-secret:}")
    private String secret;

    public ModerationDecisionDelivery(ModerationEnforcementClients.Users users,
            ModerationEnforcementClients.Identity identity, ModerationEnforcementClients.Products products,
            MarketplaceTargetClients.Reviews reviews, ModerationEnforcementClients.Notifications notifications,
            ModerationActionRecordMapper actions, ObjectMapper json) {
        this.users=users; this.identity=identity; this.products=products; this.reviews=reviews;
        this.notifications=notifications; this.actions=actions; this.json=json;
    }

    // Reporter IDs are identity IDs in existing moderation records. Notification recipients are profile IDs.
    public void prepare(ModerationReportRecord report, Long admin, String token, String enforcement) {
        String action = enforcement == null || enforcement.isBlank() ? "NONE" : enforcement;
        String target = report.getTargetType();
        if (!Set.of("NONE","WARNING","SUSPEND_USER","RESTRICT_PRODUCT").contains(action)
                || ("SUSPEND_USER".equals(action) && !"USER".equals(target))
                || ("RESTRICT_PRODUCT".equals(action) && !"PRODUCT".equals(target))
                || ("WARNING".equals(action) && !Set.of("USER","PRODUCT","REVIEW").contains(target))
                || ("DISMISSED".equals(report.getStatus()) && !"NONE".equals(action))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enforcement is not valid for this report");
        }

        // Resolve and validate recipients before making changes to downstream services.
        long reporter = id(data(users.byIdentity(token,report.getReporterId())),"id");
        Long recipient = null;
        Long account = null;
        if (!"NONE".equals(action)) {
            switch (target) {
                case "USER" -> {
                    Map<?,?> profile = data(users.byProfile(token,report.getTargetId()));
                    recipient = id(profile,"id");
                    account = id(profile,"identityId");
                }
                case "PRODUCT" -> recipient = id(data(products.find(token,report.getTargetId())),"sellerId");
                case "REVIEW" -> recipient = id(data(reviews.find(report.getTargetId())),"reviewerId");
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
        }

        String publicMessage = "Report #" + report.getId() + " was " +
                ("DISMISSED".equals(report.getStatus()) ? "dismissed" : "resolved") +
                ". " + report.getResolution();
        queue(report,admin,reporter,"Report review completed",publicMessage,"MODERATION_REPORT",report.getId().toString(),"reporter");
        if (recipient != null) {
            // A separate, generic notice deliberately omits report ID, reporter and private notes.
            String notice = switch(action) {
                case "SUSPEND_USER" -> "Your account has been suspended following a moderation review.";
                case "RESTRICT_PRODUCT" -> "Your listing #" + report.getTargetId() + " has been restricted following a moderation review.";
                default -> "A moderation review resulted in a warning regarding your " + target.toLowerCase(java.util.Locale.ROOT) + ". Please follow the marketplace community standards.";
            };
            queue(report,admin,recipient,"Moderation action",notice,"MODERATION_ACTION",null,"target");
        }

        // The existing trusted admin APIs enforce account and listing restrictions.
        // Both are idempotent; if the downstream call fails, the report transaction rolls back.
        if ("SUSPEND_USER".equals(action)) data(identity.suspend(token,account));
        if ("RESTRICT_PRODUCT".equals(action)) data(products.restrict(token,report.getTargetId()));
        if (!"NONE".equals(action)) save(report,admin,"ENFORCEMENT",action);
    }

    private static Map<?,?> data(Map<String,Object> response) {
        if (response == null || !(response.get("code") instanceof Number code) ||
                code.intValue()!=200 || !(response.get("data") instanceof Map<?,?> result)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Moderation downstream service returned an invalid response");
        }
        return result;
    }

    private static long id(Map<?,?> result,String name) {
        Object value = result.get(name);
        if (!(value instanceof Number n) || n.longValue()<=0)
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Could not verify recipient identity");
        return n.longValue();
    }

    private void queue(ModerationReportRecord report,Long admin,long recipient,String title,
                       String message,String referenceType,String referenceId,String audience) {
        Map<String,Object> event = new java.util.LinkedHashMap<>();
        event.put("recipientUserId",recipient);
        event.put("type","MODERATION_DECISION");
        event.put("title",title);
        event.put("message",message);
        event.put("referenceType",referenceType);
        if (referenceId!=null) event.put("referenceId",referenceId);
        event.put("eventId","moderation:"+report.getId()+":"+audience);
        try {
            save(report,admin,"NOTIFICATION_PENDING",json.writeValueAsString(event));
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new IllegalStateException("Cannot encode moderation notification",ex);
        }
    }

    private void save(ModerationReportRecord report,Long admin,String type,String details) {
        ModerationActionRecord row = new ModerationActionRecord();
        row.setReportId(report.getId()); row.setAdminId(admin); row.setActionType(type);
        row.setDetails(details); row.setCreatedAt(LocalDateTime.now());
        if (actions.insert(row)!=1) throw new IllegalStateException("Cannot save moderation action");
    }

    // Durable outbox uses the existing action table. Stable event IDs prevent duplicates on retry.
    @Scheduled(fixedDelayString="${moderation.notification.retry-ms:5000}")
    public void deliverPending() {
        if (secret==null || secret.isBlank()) return;
        var pending=actions.selectList(new LambdaQueryWrapper<ModerationActionRecord>()
                .eq(ModerationActionRecord::getActionType,"NOTIFICATION_PENDING")
                .orderByAsc(ModerationActionRecord::getCreatedAt,ModerationActionRecord::getId).last("LIMIT 50"));
        for (var row:pending) {
            try {
                Map<String,Object> event=json.readValue(row.getDetails(),new TypeReference<Map<String,Object>>(){});
                data(notifications.send(secret,event));
                actions.update(null,new LambdaUpdateWrapper<ModerationActionRecord>()
                    .eq(ModerationActionRecord::getId,row.getId())
                    .eq(ModerationActionRecord::getActionType,"NOTIFICATION_PENDING")
                    .set(ModerationActionRecord::getActionType,"NOTIFICATION_SENT")
                    .set(ModerationActionRecord::getDetails,"Moderation notification delivered"));
            } catch (Exception ex) {
                log.warn("Moderation notification {} pending retry ({})",row.getId(),ex.getClass().getSimpleName());
                // Move failed rows behind other events; preserve the event data for retry.
                actions.update(null,new LambdaUpdateWrapper<ModerationActionRecord>()
                    .eq(ModerationActionRecord::getId,row.getId())
                    .eq(ModerationActionRecord::getActionType,"NOTIFICATION_PENDING")
                    .set(ModerationActionRecord::getCreatedAt,LocalDateTime.now()));
            }
        }
    }
}
