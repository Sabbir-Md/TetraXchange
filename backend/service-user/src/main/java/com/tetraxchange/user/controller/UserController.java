package com.tetraxchange.user.controller;

import com.tetraxchange.common.Result;
import com.tetraxchange.user.dto.request.CreateUserRequest;
import com.tetraxchange.user.dto.request.UpdateUserRequest;
import com.tetraxchange.user.dto.response.PublicUserResponse;
import com.tetraxchange.user.dto.response.UserResponse;
import com.tetraxchange.user.service.IUserService;

import jakarta.annotation.Resource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import com.tetraxchange.common.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;

    @Value("${server.port}")
    private int port;

    // ========================================
    // Create User Profile
    // ========================================

    @PostMapping("/Create")
    public Result<UserResponse> createUser(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody CreateUserRequest request
    ) {

        Integer identityId =
                Integer.valueOf(jwt.getSubject());

        String username =
                jwt.getClaimAsString("username");

        String email =
                jwt.getClaimAsString("email");

        return Result.success(
                userService.createUser(
                        identityId,
                        username,
                        email,
                        request
                )
        );
    }

    // ========================================
    // Get Own User Profile
    // ========================================

    @GetMapping("/Me")
    public Result<UserResponse> getMyProfile(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Integer identityId =
                Integer.valueOf(jwt.getSubject());

        return Result.success(
                userService.getUserProfile(identityId)
        );
    }

    // ========================================
    // Update Own User Profile
    // ========================================

    @PutMapping("/Update")
    public Result<UserResponse> updateUser(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody UpdateUserRequest request
    ) {

        Integer identityId =
                Integer.valueOf(jwt.getSubject());

        return Result.success(
                userService.updateUser(
                        identityId,
                        request
                )
        );
    }

    // ========================================
    // Find Public User Profile
    // ========================================

    @GetMapping("/Find/{id}")
    public Result<PublicUserResponse> findById(
            @PathVariable Integer id
    ) {

        return Result.success(
                userService.findById(id)
        );
    }

    // ========================================
    // Find Public User Profiles
    // ========================================

    @GetMapping("/FindAll")
    public Result<List<PublicUserResponse>> findAll() {

        return Result.success(
                userService.findAll()
        );
    }

    // Internal identifier mapping: never expose private profile fields.
    @GetMapping("/internal/admin/identity/{id}")
    public Result<Map<String, Integer>> profileForIdentity(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Integer id) {
        requireAdmin(jwt);
        User user = userService.lambdaQuery().eq(User::getIdentityId, id).one();
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return Result.success(Map.of("id", user.getId(), "identityId", user.getIdentityId()));
    }

    @GetMapping("/internal/admin/profile/{id}")
    public Result<Map<String, Integer>> identityForProfile(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Integer id) {
        requireAdmin(jwt);
        User user = userService.getById(id);
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return Result.success(Map.of("id", user.getId(), "identityId", user.getIdentityId()));
    }

    private void requireAdmin(Jwt jwt) {
        if (jwt == null || !"ADMIN".equals(jwt.getClaimAsString("role"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    // ========================================
    // Load Balancing Test
    // ========================================

    @GetMapping("/port")
    public Result<Integer> getPort() {

        return Result.success(port);
    }
}