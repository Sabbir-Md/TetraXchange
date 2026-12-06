
package com.tetraxchange.review.service.impl;

import com.tetraxchange.common.Review;
import com.tetraxchange.review.dto.request.CreateReviewRequest;
import com.tetraxchange.review.dto.request.UpdateReviewRequest;
import com.tetraxchange.review.dto.response.ReviewResponse;
import com.tetraxchange.review.mapper.ReviewMapper;
import com.tetraxchange.review.service.IReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReviewServiceImpl implements IReviewService {

    private final ReviewMapper reviewMapper;

    public ReviewServiceImpl(ReviewMapper reviewMapper) {
        this.reviewMapper = reviewMapper;
    }

    @Override
    public ReviewResponse createReview(CreateReviewRequest request) {

        if (request.getReviewerId().equals(request.getRevieweeId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Users cannot review themselves"
            );
        }

        if (reviewMapper.existsByOrderIdAndReviewerId(
                request.getOrderId(), request.getReviewerId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already reviewed this order"
            );
        }

        Review review = new Review();

        review.setOrderId(request.getOrderId());
        review.setReviewerId(request.getReviewerId());
        review.setRevieweeId(request.getRevieweeId());
        review.setProductId(request.getProductId());
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        reviewMapper.insertReview(review);

        return convertToResponse(reviewMapper.findById(review.getId()));
    }

    @Override
    public ReviewResponse getReviewById(Long id) {

        Review review = reviewMapper.findById(id);

        if (review == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Review not found"
            );
        }

        return convertToResponse(review);
    }

    @Override
    public List<ReviewResponse> getAllReviews() {

        return reviewMapper.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public List<ReviewResponse> getReviewsByUserId(Long userId) {

        return reviewMapper.findByRevieweeId(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public ReviewResponse updateReview(
            Long id, UpdateReviewRequest request) {

        Review review = reviewMapper.findById(id);

        if (review == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Review not found"
            );
        }

        review.setRating(request.getRating());
        review.setComment(request.getComment());

        reviewMapper.updateReview(review);

        return convertToResponse(reviewMapper.findById(id));
    }

    @Override
    public void deleteReview(Long id) {

        Review review = reviewMapper.findById(id);

        if (review == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Review not found"
            );
        }

        reviewMapper.deleteReview(id);
    }

    private ReviewResponse convertToResponse(Review review) {

        ReviewResponse response = new ReviewResponse();

        response.setId(review.getId());
        response.setOrderId(review.getOrderId());
        response.setReviewerId(review.getReviewerId());
        response.setRevieweeId(review.getRevieweeId());
        response.setProductId(review.getProductId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());
        response.setUpdatedAt(review.getUpdatedAt());

        return response;
    }
}
