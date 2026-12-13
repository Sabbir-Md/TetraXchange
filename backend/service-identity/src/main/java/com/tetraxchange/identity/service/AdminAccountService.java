
package com.tetraxchange.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tetraxchange.common.Identity;
import com.tetraxchange.identity.dto.response.AdminAccountResponse;
import com.tetraxchange.identity.mapper.IdentityMapper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AdminAccountService {

    private final IdentityMapper identityMapper;

    private static final Set<String> VALID_ROLES =
            Set.of("ADMIN", "BUYER", "SELLER");

    public AdminAccountService(
            IdentityMapper identityMapper
    ) {
        this.identityMapper = identityMapper;
    }

    public record AccountPage(
            List<AdminAccountResponse> items,
            int page,
            int size,
            long totalElements,
            long totalPages
    ) {}

    // ========================================
    // List and Search Accounts
    // ========================================

    @Transactional(readOnly = true)
    public AccountPage findAll(
            String keyword,
            String role,
            Boolean active,
            int page,
            int size
    ) {

        validatePagination(page, size);

        if (keyword != null && keyword.length() > 254) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search keyword is too long"
            );
        }

        LambdaQueryWrapper<Identity> query =
                new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isBlank()) {

            String search = keyword.trim();

            query.and(condition -> condition
                    .like(Identity::getUsername, search)
                    .or()
                    .like(Identity::getEmail, search));
        }

        if (role != null && !role.isBlank()) {

            String normalizedRole =
                    role.trim().toUpperCase(Locale.ROOT);

            if (!VALID_ROLES.contains(normalizedRole)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid account role"
                );
            }

            query.eq(
                    Identity::getRole,
                    normalizedRole
            );
        }

        if (active != null) {

            query.eq(
                    Identity::getIsActive,
                    active
            );
        }

        long total = identityMapper.selectCount(query);

        long offset = (long) (page - 1) * size;

        query.select(
                        Identity::getId,
                        Identity::getUsername,
                        Identity::getEmail,
                        Identity::getRole,
                        Identity::getIsActive,
                        Identity::getCreatedAt
                )
                .orderByDesc(Identity::getCreatedAt)
                .orderByDesc(Identity::getId)
                .last("LIMIT " + size + " OFFSET " + offset);

        List<AdminAccountResponse> accounts =
                identityMapper.selectList(query)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return new AccountPage(
                accounts,
                page,
                size,
                total,
                (total + size - 1) / size
        );
    }

    // ========================================
    // Find Account Details
    // ========================================

    @Transactional(readOnly = true)
    public AdminAccountResponse findById(Integer id) {

        return toResponse(requireAccount(id));
    }

    // ========================================
    // Account Statistics
    // ========================================

    @Transactional(readOnly = true)
    public Map<String, Long> statistics() {

        Map<String, Long> result =
                new LinkedHashMap<>();

        result.put(
                "totalAccounts",
                identityMapper.selectCount(
                        new LambdaQueryWrapper<>()
                )
        );

        result.put(
                "activeAccounts",
                countByStatus(true)
        );

        result.put(
                "suspendedAccounts",
                countByStatus(false)
        );

        result.put(
                "buyers",
                countByRole("BUYER")
        );

        result.put(
                "sellers",
                countByRole("SELLER")
        );

        result.put(
                "administrators",
                countByRole("ADMIN")
        );

        return result;
    }

    // ========================================
    // Suspend or Activate Account
    // ========================================

    @Transactional
    public AdminAccountResponse updateStatus(
            Integer adminId,
            Integer targetId,
            boolean active
    ) {

        if (adminId == null || adminId <= 0
                || targetId == null || targetId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid account identity"
            );
        }

        Identity administrator = requireAccount(adminId);

        if (!"ADMIN".equals(administrator.getRole())
                || !Boolean.TRUE.equals(
                administrator.getIsActive()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Active administrator required"
            );
        }

        if (adminId.equals(targetId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrators cannot change their own status"
            );
        }

        Identity target =
                identityMapper.lockIdentity(targetId);

        if (target == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Account not found"
            );
        }

        // Protect administrator accounts.
        if ("ADMIN".equals(target.getRole())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator accounts cannot be modified here"
            );
        }

        // Idempotent status update.
        if (Boolean.valueOf(active).equals(
                target.getIsActive()
        )) {
            return toResponse(target);
        }

        int updated = identityMapper.update(
                null,
                new LambdaUpdateWrapper<Identity>()
                        .eq(Identity::getId, targetId)
                        .in(
                                Identity::getRole,
                                "BUYER",
                                "SELLER"
                        )
                        .set(
                                Identity::getIsActive,
                                active
                        )
        );

        if (updated != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to update account status"
            );
        }

        target.setIsActive(active);

        return toResponse(target);
    }

    // ========================================
    // Helper Methods
    // ========================================

    private Identity requireAccount(Integer id) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid account ID"
            );
        }

        Identity identity =
                identityMapper.selectOne(
                        new LambdaQueryWrapper<Identity>()
                                .select(
                                        Identity::getId,
                                        Identity::getUsername,
                                        Identity::getEmail,
                                        Identity::getRole,
                                        Identity::getIsActive,
                                        Identity::getCreatedAt
                                )
                                .eq(Identity::getId, id)
                );

        if (identity == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Account not found"
            );
        }

        return identity;
    }

    private long countByRole(String role) {

        return identityMapper.selectCount(
                new LambdaQueryWrapper<Identity>()
                        .eq(Identity::getRole, role)
        );
    }

    private long countByStatus(boolean active) {

        return identityMapper.selectCount(
                new LambdaQueryWrapper<Identity>()
                        .eq(Identity::getIsActive, active)
        );
    }

    private void validatePagination(int page, int size) {

        if (page < 1 || page > 10000
                || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 1-10000 and size must be 1-100"
            );
        }
    }

    private AdminAccountResponse toResponse(
            Identity identity
    ) {

        return new AdminAccountResponse(
                identity.getId(),
                identity.getUsername(),
                identity.getEmail(),
                identity.getRole(),
                identity.getIsActive(),
                identity.getCreatedAt()
        );
    }
}
