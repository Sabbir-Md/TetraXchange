
package com.tetraxchange.identity.controller;

import com.tetraxchange.common.Result;

import com.tetraxchange.identity.dto.request.LoginRequest;
import com.tetraxchange.identity.dto.request.RegisterRequest;
import com.tetraxchange.identity.dto.request.ChangeUsernameRequest;

import com.tetraxchange.identity.dto.response.IdentityResponse;
import com.tetraxchange.identity.service.IIdentityService;

import jakarta.annotation.Resource;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/identity")
public class IdentityController {

    @Resource
    private IIdentityService identityService;

    // ========================================
    // REGISTER
    // ========================================

    @PostMapping("/Register")
    public Result<IdentityResponse> register(
            @RequestBody RegisterRequest request
    ) {

        return Result.success(
                identityService.register(request)
        );
    }

    // ========================================
    // LOGIN
    // ========================================

    @PostMapping("/Login")
    public Result<IdentityResponse> login(
            @RequestBody LoginRequest request
    ) {

        return Result.success(
                identityService.login(request)
        );
    }

    // ========================================
    // CHANGE PASSWORD
    // ========================================

    public record PasswordChange(
            String currentPassword,
            String newPassword
    ) {}

    @PutMapping("/password")
    public Result<Boolean> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody PasswordChange request
    ) {

        identityService.changePassword(
                Integer.valueOf(jwt.getSubject()),
                request.currentPassword(),
                request.newPassword()
        );

        return Result.success(true);
    }

    // ========================================
    // CHANGE USERNAME
    // ========================================

    @PutMapping("/username")
    public Result<IdentityResponse> changeUsername(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ChangeUsernameRequest request
    ) {

        Integer identityId =
                Integer.valueOf(jwt.getSubject());

        return Result.success(
                identityService.changeUsername(
                        identityId,
                        request
                )
        );
    }

    // ========================================
    // FIND OWN IDENTITY
    // ========================================

    @GetMapping("/Find/{id}")
    public Result<IdentityResponse> findById(
            @PathVariable Integer id,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Integer authenticatedId =
                Integer.valueOf(jwt.getSubject());

        if (!authenticatedId.equals(id)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another identity"
            );
        }

        return Result.success(
                identityService.findById(id)
        );
    }

    // ========================================
    // GET CURRENT IDENTITY
    // ========================================

    @GetMapping("/Me")
    public Result<IdentityResponse> getCurrentIdentity(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Integer identityId =
                Integer.valueOf(jwt.getSubject());

        return Result.success(
                identityService.findById(identityId)
        );
    }
}
