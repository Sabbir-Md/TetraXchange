
package com.tetraxchange.admin.service;

import com.tetraxchange.admin.audit.AdminAuditService;
import com.tetraxchange.admin.client.IdentityAdminClient;
import com.tetraxchange.admin.dto.AdminUserResponse;
import com.tetraxchange.admin.dto.PageResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class AdminUserService {

    private final IdentityAdminClient identityClient;
    private final DownstreamResponseService responses;
    private final AdminAuditService auditService;
    private final AdminIdentityService adminIdentity;

    public AdminUserService(
            IdentityAdminClient identityClient,
            DownstreamResponseService responses,
            AdminAuditService auditService,
            AdminIdentityService adminIdentity
    ) {

        this.identityClient = identityClient;
        this.responses = responses;
        this.auditService = auditService;
        this.adminIdentity = adminIdentity;
    }

    // ========================================
    // List and Search Accounts
    // ========================================

    public PageResponse<AdminUserResponse> findAll(
            String keyword,
            String role,
            Boolean active,
            int page,
            int size
    ) {

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        return responses.requireSuccess(
                identityClient.findAll(
                        keyword,
                        role,
                        active,
                        page,
                        size
                ),
                "Identity Service"
        );
    }

    // ========================================
    // Find Account
    // ========================================

    public AdminUserResponse findById(Integer id) {

        return responses.requireSuccess(
                identityClient.findById(id),
                "Identity Service"
        );
    }

    // ========================================
    // Account Statistics
    // ========================================

    public Map<String, Long> statistics() {

        return responses.requireSuccess(
                identityClient.statistics(),
                "Identity Service"
        );
    }

    // ========================================
    // Suspend Account
    // ========================================

    public AdminUserResponse suspend(
            Integer id,
            String reason
    ) {

        return updateStatus(id, reason, false);
    }

    // ========================================
    // Activate Account
    // ========================================

    public AdminUserResponse activate(
            Integer id,
            String reason
    ) {

        return updateStatus(id, reason, true);
    }

    // ========================================
    // Update Account Status
    // ========================================

    private AdminUserResponse updateStatus(
            Integer id,
            String reason,
            boolean active
    ) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid account ID"
            );
        }

        if (reason == null || reason.isBlank()
                || reason.length() > 400) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A reason of 1-400 characters is required"
            );
        }

        long adminId = adminIdentity.getAdminId();

        if (adminId == id.longValue()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot change your own account status"
            );
        }

        String action = active
                ? "ACCOUNT_ACTIVATE"
                : "ACCOUNT_SUSPEND";

        auditService.record(
                action,
                "service-identity",
                "ACCOUNT",
                id.toString(),
                reason.trim(),
                "PENDING"
        );

        AdminUserResponse account;

        try {

            account = responses.requireSuccess(
                    active
                            ? identityClient.activate(id)
                            : identityClient.suspend(id),
                    "Identity Service"
            );

        } catch (RuntimeException exception) {

            auditService.record(
                    action,
                    "service-identity",
                    "ACCOUNT",
                    id.toString(),
                    "Operation not confirmed: " + reason.trim(),
                    "FAILURE"
            );

            throw exception;
        }

        auditService.record(
                action,
                "service-identity",
                "ACCOUNT",
                id.toString(),
                reason.trim(),
                "SUCCESS"
        );

        return account;
    }
}
