
package com.tetraxchange.admin.api;

import com.tetraxchange.admin.dto.AdminUserResponse;
import com.tetraxchange.admin.dto.PageResponse;
import com.tetraxchange.admin.service.AdminUserService;
import com.tetraxchange.common.Result;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping({"/users", "/admin/users"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService userService;

    public AdminUserController(
            AdminUserService userService
    ) {
        this.userService = userService;
    }

    public record StatusRequest(

            @NotBlank
            @Size(max = 400)
            String reason

    ) {}

    // ========================================
    // List and Search Accounts
    // ========================================

    @GetMapping
    public Result<PageResponse<AdminUserResponse>> findAll(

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

        return Result.success(
                userService.findAll(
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
    public Result<AdminUserResponse> findById(
            @PathVariable Integer id
    ) {

        return Result.success(
                userService.findById(id)
        );
    }

    // ========================================
    // Account Statistics
    // ========================================

    @GetMapping("/statistics")
    public Result<Map<String, Long>> statistics() {

        return Result.success(
                userService.statistics()
        );
    }

    // ========================================
    // Suspend Account
    // ========================================

    @PutMapping("/{id}/suspend")
    public Result<AdminUserResponse> suspend(

            @PathVariable Integer id,

            @Valid @RequestBody StatusRequest request
    ) {

        return Result.success(
                userService.suspend(
                        id,
                        request.reason()
                )
        );
    }

    // ========================================
    // Activate Account
    // ========================================

    @PutMapping("/{id}/activate")
    public Result<AdminUserResponse> activate(

            @PathVariable Integer id,

            @Valid @RequestBody StatusRequest request
    ) {

        return Result.success(
                userService.activate(
                        id,
                        request.reason()
                )
        );
    }
}
