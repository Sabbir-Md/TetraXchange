
package com.tetraxchange.review.service;

import com.tetraxchange.review.dto.request.CreateReviewRequest;
import com.tetraxchange.review.dto.request.UpdateReviewRequest;
import com.tetraxchange.review.dto.response.ReviewResponse;

import java.util.List;

public interface IReviewService {

    ReviewResponse createReview(CreateReviewRequest request);

    ReviewResponse getReviewById(Long id);

    List<ReviewResponse> getAllReviews();

    List<ReviewResponse> getReviewsByUserId(Long userId);

    ReviewResponse updateReview(Long id, UpdateReviewRequest request);

    void deleteReview(Long id);
}
