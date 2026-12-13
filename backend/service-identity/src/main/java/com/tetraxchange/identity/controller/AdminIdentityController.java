
package com.tetraxchange.identity.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.identity.dto.response.AdminAccountResponse;
import com.tetraxchange.identity.service.AdminAccountService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/identity/admin/accounts")
public class AdminIdentityController {

    private final AdminAccountService accountService;

    public AdminIdentityController(
            AdminAccountService accountService
    ) {
        this.accountService = accountService;
    }

    // ========================================
    // List Accounts
    // ========================================

    @GetMapping
    public Result<AdminAccountService.AccountPage> findAll(

            @AuthenticationPrincipal Jwt jwt,

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            String role,

            @RequestParam(required = false)
            Boolean active,

            @RequestParam(defaultValue = "1")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {

        requireAdmin(jwt);

        return Result.success(
                accountService.findAll(
                        keyword,
                        role,
                        active,
                        page,
                        size
                )
        );
    }

    // ========================================
    // Account Details
    // ========================================

    @GetMapping("/{id}")
    public Result<AdminAccountResponse> findById(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Integer id
    ) {

        requireAdmin(jwt);

        return Result.success(
                accountService.findById(id)
        );
    }

    // ========================================
    // Account Statistics
    // ========================================

    @GetMapping("/statistics")
    public Result<Map<String, Long>> statistics(
            @AuthenticationPrincipal Jwt jwt
    ) {

        requireAdmin(jwt);

        return Result.success(
                accountService.statistics()
        );
    }

    // ========================================
    // Suspend Account
    // ========================================

    @PutMapping("/{id}/suspend")
    public Result<AdminAccountResponse> suspend(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Integer id
    ) {

        Integer adminId = requireAdmin(jwt);

        return Result.success(
                accountService.updateStatus(
                        adminId,
                        id,
                        false
                )
        );
    }

    // ========================================
    // Activate Account
    // ========================================

    @PutMapping("/{id}/activate")
    public Result<AdminAccountResponse> activate(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Integer id
    ) {

        Integer adminId = requireAdmin(jwt);

        return Result.success(
                accountService.updateStatus(
                        adminId,
                        id,
                        true
                )
        );
    }

    // ========================================
    // Verify Administrator
    // ========================================

    private Integer requireAdmin(Jwt jwt) {

        if (jwt == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        if (!"ADMIN".equals(
                jwt.getClaimAsString("role")
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator access required"
            );
        }

        Integer adminId;

        try {
            adminId = Integer.valueOf(jwt.getSubject());

        } catch (NumberFormatException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid administrator identity"
            );
        }

        AdminAccountResponse administrator =
                accountService.findById(adminId);

        if (!"ADMIN".equals(administrator.role())
                || !Boolean.TRUE.equals(
                administrator.isActive()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator account unavailable"
            );
        }

        return adminId;
    }
}
