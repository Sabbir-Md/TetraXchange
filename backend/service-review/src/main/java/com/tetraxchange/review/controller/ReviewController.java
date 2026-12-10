package com.tetraxchange.review.controller;

import com.tetraxchange.common.Result;

import com.tetraxchange.review.dto.request.CreateReviewRequest;
import com.tetraxchange.review.dto.request.UpdateReviewRequest;
import com.tetraxchange.review.dto.response.ReviewResponse;
import com.tetraxchange.review.dto.response.ReviewSummaryResponse;
import com.tetraxchange.review.service.AuthenticatedUserService;
import com.tetraxchange.review.service.IReviewService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Resource
    private IReviewService reviewService;

    @Resource
    private AuthenticatedUserService authenticatedUserService;


    // ========================================
    // CREATE REVIEW
    // ========================================

    @PostMapping
    public ResponseEntity<Result<ReviewResponse>> createReview(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            CreateReviewRequest request

    ) {

        Long reviewerId =
                authenticatedUserService.resolveUserId(jwt);

        ReviewResponse review =
                reviewService.createReview(
                        reviewerId,
                        "Bearer " + jwt.getTokenValue(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Result.success(review));
    }


    // ========================================
    // FIND PUBLIC REVIEW
    // ========================================

    @GetMapping("/Find/{id}")
    public Result<ReviewResponse> getReviewById(
            @PathVariable Long id
    ) {

        return Result.success(
                reviewService.getReviewById(id)
        );
    }


    // ========================================
    // PRODUCT REVIEWS
    // ========================================

    @GetMapping("/Product/{productId}")
    public Result<List<ReviewResponse>> getProductReviews(
            @PathVariable Long productId
    ) {

        return Result.success(
                reviewService.getProductReviews(productId)
        );
    }


    // ========================================
    // PRODUCT RATING SUMMARY
    // ========================================

    @GetMapping("/Product/{productId}/Summary")
    public Result<ReviewSummaryResponse> getProductSummary(
            @PathVariable Long productId
    ) {

        return Result.success(
                reviewService.getProductSummary(productId)
        );
    }


    // ========================================
    // SELLER REVIEWS
    // ========================================

    @GetMapping("/Seller/{sellerId}")
    public Result<List<ReviewResponse>> getSellerReviews(
            @PathVariable Long sellerId
    ) {

        return Result.success(
                reviewService.getSellerReviews(sellerId)
        );
    }


    // ========================================
    // MY REVIEWS
    // ========================================

    @GetMapping("/MyReviews")
    public Result<List<ReviewResponse>> getMyReviews(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long reviewerId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                reviewService.getMyReviews(reviewerId)
        );
    }


    // ========================================
    // UPDATE OWN REVIEW
    // ========================================

    @PutMapping("/{id}")
    public Result<ReviewResponse> updateReview(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Long id,

            @Valid @RequestBody
            UpdateReviewRequest request

    ) {

        Long reviewerId =
                authenticatedUserService.resolveUserId(jwt);

        return Result.success(
                reviewService.updateReview(
                        id,
                        reviewerId,
                        request
                )
        );
    }


    // ========================================
    // DELETE OWN REVIEW
    // ========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable Long id

    ) {

        Long reviewerId =
                authenticatedUserService.resolveUserId(jwt);

        reviewService.deleteReview(
                id,
                reviewerId
        );

        return ResponseEntity.noContent().build();
    }
}