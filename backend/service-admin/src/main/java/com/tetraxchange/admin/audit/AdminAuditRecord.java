package com.tetraxchange.admin.audit;

import java.time.Instant;

public record AdminAuditRecord(Long id, Long administratorIdentityId, Long administratorUserId,
        String actionType, String targetService, String targetType, String targetId,
        String actionDescription, String result, Instant createdAt) {}