package com.tetraxchange.review.service;

import com.tetraxchange.review.dto.request.CreateReviewRequest;
import com.tetraxchange.review.dto.request.UpdateReviewRequest;
import com.tetraxchange.review.dto.response.ReviewResponse;
import com.tetraxchange.review.dto.response.ReviewSummaryResponse;

import java.util.List;

public interface IReviewService {

    ReviewResponse createReview(
            Long reviewerId,
            String authorization,
            CreateReviewRequest request
    );

    ReviewResponse getReviewById(Long id);

    List<ReviewResponse> getProductReviews(
            Long productId
    );

    List<ReviewResponse> getSellerReviews(
            Long sellerId
    );

    List<ReviewResponse> getMyReviews(
            Long reviewerId
    );

    ReviewSummaryResponse getProductSummary(
            Long productId
    );

    ReviewResponse updateReview(
            Long id,
            Long reviewerId,
            UpdateReviewRequest request
    );

    void deleteReview(
            Long id,
            Long reviewerId
    );
}