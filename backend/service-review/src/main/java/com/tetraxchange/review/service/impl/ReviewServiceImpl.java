package com.tetraxchange.review.service.impl;

import com.fasterxml.jackson.databind.JsonNode;

import com.tetraxchange.common.Result;
import com.tetraxchange.common.Review;

import com.tetraxchange.review.client.OrderClient;
import com.tetraxchange.review.dto.request.CreateReviewRequest;
import com.tetraxchange.review.dto.request.UpdateReviewRequest;
import com.tetraxchange.review.dto.response.ReviewResponse;
import com.tetraxchange.review.dto.response.ReviewSummaryResponse;
import com.tetraxchange.review.mapper.ReviewMapper;
import com.tetraxchange.review.service.IReviewService;

import feign.FeignException;
import jakarta.annotation.Resource;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReviewServiceImpl implements IReviewService {

    @Resource
    private ReviewMapper reviewMapper;

    @Resource
    private OrderClient orderClient;


    // ========================================
    // CREATE VERIFIED PURCHASE REVIEW
    // ========================================

    @Override
    public ReviewResponse createReview(
            Long reviewerId,
            String authorization,
            CreateReviewRequest request
    ) {

        validatePositiveId(
                request.getOrderId(),
                "Order ID"
        );

        validatePositiveId(
                reviewerId,
                "Reviewer ID"
        );

        validateRating(request.getRating());

        String comment =
                normalizeComment(request.getComment());

        // Retrieve verified order information.

        JsonNode order = findOrder(
                request.getOrderId(),
                authorization
        );

        Long orderId = readPositiveLong(order, "id");

        Long buyerId = readPositiveLong(order, "buyerId");

        Long sellerId = readPositiveLong(order, "sellerId");

        Long productId = readPositiveLong(order, "productId");

        if (!orderId.equals(request.getOrderId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid order response"
            );
        }

        // Only the buyer can review a completed purchase.

        if (!reviewerId.equals(buyerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the buyer can review this order"
            );
        }

        if (reviewerId.equals(sellerId)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Users cannot review themselves"
            );
        }

        JsonNode statusNode = order.get("status");

        if (statusNode == null || !statusNode.isTextual()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid order status"
            );
        }

        if (!"COMPLETED".equals(statusNode.asText())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only completed orders can be reviewed"
            );
        }

        // Check whether this order has already been reviewed.

        if (reviewMapper.existsByOrderIdAndReviewerId(
                orderId,
                reviewerId
        )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already reviewed this order"
            );
        }

        // Build review using trusted server-side information.

        Review review = new Review();

        review.setOrderId(orderId);
        review.setReviewerId(reviewerId);
        review.setRevieweeId(sellerId);
        review.setProductId(productId);
        review.setRating(request.getRating());
        review.setComment(comment);

        try {

            int inserted = reviewMapper.insertReview(review);

            if (inserted != 1 || review.getId() == null) {

                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Unable to create review"
                );
            }

        } catch (DuplicateKeyException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already reviewed this order"
            );
        }

        return convertToResponse(
                requireReview(review.getId()),
                true
        );
    }


    // ========================================
    // FIND PUBLIC REVIEW
    // ========================================

    @Override
    public ReviewResponse getReviewById(Long id) {

        return convertToResponse(
                requireReview(id),
                false
        );
    }


    // ========================================
    // PRODUCT REVIEWS
    // ========================================

    @Override
    public List<ReviewResponse> getProductReviews(
            Long productId
    ) {

        validatePositiveId(productId, "Product ID");

        return reviewMapper.findByProductId(productId)
                .stream()
                .map(review ->
                        convertToResponse(review, false)
                )
                .toList();
    }


    // ========================================
    // SELLER REVIEWS
    // ========================================

    @Override
    public List<ReviewResponse> getSellerReviews(
            Long sellerId
    ) {

        validatePositiveId(sellerId, "Seller ID");

        return reviewMapper.findByRevieweeId(sellerId)
                .stream()
                .map(review ->
                        convertToResponse(review, false)
                )
                .toList();
    }


    // ========================================
    // MY REVIEWS
    // ========================================

    @Override
    public List<ReviewResponse> getMyReviews(
            Long reviewerId
    ) {

        validatePositiveId(reviewerId, "Reviewer ID");

        return reviewMapper.findByReviewerId(reviewerId)
                .stream()
                .map(review ->
                        convertToResponse(review, true)
                )
                .toList();
    }


    // ========================================
    // PRODUCT RATING SUMMARY
    // ========================================

    @Override
    public ReviewSummaryResponse getProductSummary(
            Long productId
    ) {

        validatePositiveId(productId, "Product ID");

        ReviewSummaryResponse summary =
                reviewMapper.getProductSummary(productId);

        if (summary == null) {

            summary = new ReviewSummaryResponse();
        }

        summary.setProductId(productId);

        return summary;
    }


    // ========================================
    // UPDATE OWN REVIEW
    // ========================================

    @Override
    @Transactional
    public ReviewResponse updateReview(
            Long id,
            Long reviewerId,
            UpdateReviewRequest request
    ) {

        validateRating(request.getRating());

        String comment =
                normalizeComment(request.getComment());

        Review review = requireReview(id);

        verifyOwnership(review, reviewerId);

        review.setRating(request.getRating());
        review.setComment(comment);

        int updated = reviewMapper.updateReview(review);

        if (updated != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to update review"
            );
        }

        return convertToResponse(
                requireReview(id),
                true
        );
    }


    // ========================================
    // DELETE OWN REVIEW
    // ========================================

    @Override
    @Transactional
    public void deleteReview(
            Long id,
            Long reviewerId
    ) {

        Review review = requireReview(id);

        verifyOwnership(review, reviewerId);

        int deleted = reviewMapper.deleteReview(
                id,
                reviewerId
        );

        if (deleted != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to delete review"
            );
        }
    }


    // ========================================
    // RETRIEVE VERIFIED ORDER
    // ========================================

    private JsonNode findOrder(
            Long orderId,
            String authorization
    ) {

        Result<JsonNode> response;

        try {

            response = orderClient.getOrderById(
                    orderId,
                    authorization
            );

        } catch (FeignException exception) {

            if (exception.status() == 401) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authentication failed"
                );
            }

            if (exception.status() == 403) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Access to this order is forbidden"
                );
            }

            if (exception.status() == 404) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Order service is temporarily unavailable"
            );
        }

        if (response == null
                || response.getCode() != 200
                || response.getData() == null
                || !response.getData().isObject()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response from order service"
            );
        }

        return response.getData();
    }


    // ========================================
    // READ TRUSTED NUMERIC FIELD
    // ========================================

    private Long readPositiveLong(
            JsonNode object,
            String field
    ) {

        JsonNode value = object.get(field);

        if (value == null
                || !value.isIntegralNumber()
                || !value.canConvertToLong()
                || value.asLong() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid order information"
            );
        }

        return value.asLong();
    }


    // ========================================
    // REQUIRE EXISTING REVIEW
    // ========================================

    private Review requireReview(Long id) {

        validatePositiveId(id, "Review ID");

        Review review = reviewMapper.findById(id);

        if (review == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Review not found"
            );
        }

        return review;
    }


    // ========================================
    // VERIFY REVIEW OWNERSHIP
    // ========================================

    private void verifyOwnership(
            Review review,
            Long reviewerId
    ) {

        if (reviewerId == null
                || !reviewerId.equals(
                review.getReviewerId()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only modify your own reviews"
            );
        }
    }


    // ========================================
    // VALIDATE IDENTIFIER
    // ========================================

    private void validatePositiveId(
            Long id,
            String fieldName
    ) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be positive"
            );
        }
    }


    // ========================================
    // VALIDATE RATING
    // ========================================

    private void validateRating(Integer rating) {

        if (rating == null
                || rating < 1
                || rating > 5) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rating must be between 1 and 5"
            );
        }
    }


    // ========================================
    // NORMALIZE COMMENT
    // ========================================

    private String normalizeComment(String comment) {

        if (comment == null || comment.isBlank()) {

            return null;
        }

        String normalized = comment.strip();

        if (normalized.length() > 2000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Review comment cannot exceed 2000 characters"
            );
        }

        return normalized;
    }


    // ========================================
    // CONVERT TO RESPONSE DTO
    // ========================================

    private ReviewResponse convertToResponse(
            Review review,
            boolean includeOrderId
    ) {

        ReviewResponse response = new ReviewResponse();

        response.setId(review.getId());

        if (includeOrderId) {

            response.setOrderId(review.getOrderId());
        }

        response.setReviewerId(review.getReviewerId());
        response.setRevieweeId(review.getRevieweeId());
        response.setProductId(review.getProductId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setVerifiedPurchase(true);
        response.setCreatedAt(review.getCreatedAt());
        response.setUpdatedAt(review.getUpdatedAt());

        return response;
    }
}