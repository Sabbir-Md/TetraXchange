
package com.tetraxchange.admin.service;

import com.tetraxchange.admin.audit.AdminAuditService;
import com.tetraxchange.admin.client.ProductAdminClient;
import com.tetraxchange.admin.dto.AdminProductResponse;
import com.tetraxchange.admin.dto.PageResponse;

import feign.FeignException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AdminProductService {

    private static final String SERVICE_NAME =
            "service-product";

    private static final String TARGET_TYPE =
            "PRODUCT";

    private static final Set<String> VALID_STATUSES =
            Set.of("ACTIVE", "RESTRICTED");

    private final ProductAdminClient productClient;

    private final DownstreamResponseService responses;

    private final AdminAuditService auditService;

    private final AdminIdentityService adminIdentity;

    public AdminProductService(

            ProductAdminClient productClient,

            DownstreamResponseService responses,

            AdminAuditService auditService,

            AdminIdentityService adminIdentity
    ) {

        this.productClient = productClient;
        this.responses = responses;
        this.auditService = auditService;
        this.adminIdentity = adminIdentity;
    }

    // ========================================
    // List and Search Products
    // ========================================

    public PageResponse<AdminProductResponse> findAll(

            String keyword,

            String category,

            Long sellerId,

            String status,

            int page,

            int size
    ) {

        adminIdentity.requireAdmin();

        validatePagination(page, size);

        if (keyword != null && keyword.length() > 200) {

            throw badRequest(
                    "Search keyword is too long"
            );
        }

        if (category != null && category.length() > 100) {

            throw badRequest(
                    "Category is too long"
            );
        }

        if (sellerId != null && sellerId <= 0) {

            throw badRequest(
                    "Invalid seller ID"
            );
        }

        String normalizedStatus =
                normalizeStatus(status);

        return responses.requireSuccess(

                productClient.findAll(
                        keyword,
                        category,
                        sellerId,
                        normalizedStatus,
                        page,
                        size
                ),

                SERVICE_NAME
        );
    }

    // ========================================
    // Product Details
    // ========================================

    public AdminProductResponse findById(Long id) {

        adminIdentity.requireAdmin();

        validateProductId(id);

        return responses.requireSuccess(

                productClient.findById(id),

                SERVICE_NAME
        );
    }

    // ========================================
    // Product Statistics
    // ========================================

    public Map<String, Long> statistics() {

        adminIdentity.requireAdmin();

        return responses.requireSuccess(

                productClient.statistics(),

                SERVICE_NAME
        );
    }

    // ========================================
    // Restrict Product
    // ========================================

    public AdminProductResponse restrict(
            Long id,
            String reason
    ) {

        return updateStatus(
                id,
                reason,
                false
        );
    }

    // ========================================
    // Restore Product
    // ========================================

    public AdminProductResponse restore(
            Long id,
            String reason
    ) {

        return updateStatus(
                id,
                reason,
                true
        );
    }

    // ========================================
    // Update Product Listing Status
    // ========================================

    private AdminProductResponse updateStatus(

            Long id,

            String reason,

            boolean restore
    ) {

        adminIdentity.requireAdmin();

        validateProductId(id);

        validateReason(reason);

        String action = restore
                ? "PRODUCT_RESTORE"
                : "PRODUCT_RESTRICT";

        String expectedStatus = restore
                ? "ACTIVE"
                : "RESTRICTED";

        String description = reason.strip();

        // Record the attempted administrative operation.

        auditService.record(
                action,
                SERVICE_NAME,
                TARGET_TYPE,
                id.toString(),
                description,
                "PENDING"
        );

        AdminProductResponse product;

        try {

            product = responses.requireSuccess(

                    restore
                            ? productClient.restore(id)
                            : productClient.restrict(id),

                    SERVICE_NAME
            );

            if (!id.equals(product.id())
                    || !expectedStatus.equals(
                    product.listingStatus()
            )) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Unexpected product status response"
                );
            }

        } catch (FeignException exception) {

            int status = exception.status();

            // A timeout or downstream server error
            // may leave the remote outcome uncertain.

            boolean rejected =
                    status >= 400
                            && status < 500
                            && status != 408;

            auditService.record(
                    action,
                    SERVICE_NAME,
                    TARGET_TYPE,
                    id.toString(),
                    rejected
                            ? "Operation rejected: " + description
                            : "Outcome unconfirmed: " + description,
                    rejected ? "FAILURE" : "PENDING"
            );

            throw exception;

        } catch (RuntimeException exception) {

            auditService.record(
                    action,
                    SERVICE_NAME,
                    TARGET_TYPE,
                    id.toString(),
                    "Outcome unconfirmed: " + description,
                    "PENDING"
            );

            throw exception;
        }

        // Record confirmed successful operation.

        auditService.record(
                action,
                SERVICE_NAME,
                TARGET_TYPE,
                id.toString(),
                description,
                "SUCCESS"
        );

        return product;
    }

    // ========================================
    // Validate Product ID
    // ========================================

    private void validateProductId(Long id) {

        if (id == null || id <= 0) {

            throw badRequest(
                    "Invalid product ID"
            );
        }
    }

    // ========================================
    // Validate Administrative Reason
    // ========================================

    private void validateReason(String reason) {

        if (reason == null
                || reason.isBlank()
                || reason.length() > 400) {

            throw badRequest(
                    "A reason of 1-400 characters is required"
            );
        }
    }

    // ========================================
    // Validate Pagination
    // ========================================

    private void validatePagination(
            int page,
            int size
    ) {

        if (page < 1
                || page > 10000
                || size < 1
                || size > 100) {

            throw badRequest(
                    "Page must be 1-10000 and size must be 1-100"
            );
        }
    }

    // ========================================
    // Normalize Listing Status
    // ========================================

    private String normalizeStatus(String status) {

        if (status == null || status.isBlank()) {

            return null;
        }

        String normalized =
                status.strip().toUpperCase(Locale.ROOT);

        if (!VALID_STATUSES.contains(normalized)) {

            throw badRequest(
                    "Listing status must be ACTIVE or RESTRICTED"
            );
        }

        return normalized;
    }

    // ========================================
    // Validation Exception
    // ========================================

    private ResponseStatusException badRequest(
            String message
    ) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }
}
