package com.tetraxchange.review.mapper;

import com.tetraxchange.common.Review;
import com.tetraxchange.review.dto.response.ReviewSummaryResponse;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReviewMapper {

    // ========================================
    // CREATE REVIEW
    // ========================================

    @Insert("""
            INSERT INTO review (
                order_id,
                reviewer_id,
                reviewee_id,
                product_id,
                rating,
                comment
            )
            VALUES (
                #{orderId},
                #{reviewerId},
                #{revieweeId},
                #{productId},
                #{rating},
                #{comment}
            )
            """)
    @Options(
            useGeneratedKeys = true,
            keyProperty = "id"
    )
    int insertReview(Review review);


    // ========================================
    // FIND REVIEW BY ID
    // ========================================

    @Select("""
            SELECT *
            FROM review
            WHERE id = #{id}
            """)
    @Results(
            id = "reviewResultMap",
            value = {
                    @Result(column = "id", property = "id", id = true),
                    @Result(column = "order_id", property = "orderId"),
                    @Result(column = "reviewer_id", property = "reviewerId"),
                    @Result(column = "reviewee_id", property = "revieweeId"),
                    @Result(column = "product_id", property = "productId"),
                    @Result(column = "rating", property = "rating"),
                    @Result(column = "comment", property = "comment"),
                    @Result(column = "created_at", property = "createdAt"),
                    @Result(column = "updated_at", property = "updatedAt")
            }
    )
    Review findById(@Param("id") Long id);


    // ========================================
    // PRODUCT REVIEWS
    // ========================================

    @Select("""
            SELECT *
            FROM review
            WHERE product_id = #{productId}
            ORDER BY id DESC
            LIMIT 100
            """)
    @ResultMap("reviewResultMap")
    List<Review> findByProductId(
            @Param("productId") Long productId
    );


    // ========================================
    // SELLER REVIEWS
    // ========================================

    @Select("""
            SELECT *
            FROM review
            WHERE reviewee_id = #{sellerId}
            ORDER BY id DESC
            LIMIT 100
            """)
    @ResultMap("reviewResultMap")
    List<Review> findByRevieweeId(
            @Param("sellerId") Long sellerId
    );


    // ========================================
    // MY REVIEWS
    // ========================================

    @Select("""
            SELECT *
            FROM review
            WHERE reviewer_id = #{reviewerId}
            ORDER BY id DESC
            LIMIT 100
            """)
    @ResultMap("reviewResultMap")
    List<Review> findByReviewerId(
            @Param("reviewerId") Long reviewerId
    );


    // ========================================
    // DUPLICATE REVIEW CHECK
    // ========================================

    @Select("""
            SELECT EXISTS (
                SELECT 1
                FROM review
                WHERE order_id = #{orderId}
                  AND reviewer_id = #{reviewerId}
            )
            """)
    boolean existsByOrderIdAndReviewerId(
            @Param("orderId") Long orderId,
            @Param("reviewerId") Long reviewerId
    );


    // ========================================
    // PRODUCT RATING SUMMARY
    // ========================================

    @Select("""
            SELECT
                COALESCE(ROUND(AVG(rating), 2), 0)
                    AS average_rating,

                COUNT(*) AS total_reviews,

                COALESCE(SUM(
                    CASE WHEN rating = 5 THEN 1 ELSE 0 END
                ), 0) AS five_star,

                COALESCE(SUM(
                    CASE WHEN rating = 4 THEN 1 ELSE 0 END
                ), 0) AS four_star,

                COALESCE(SUM(
                    CASE WHEN rating = 3 THEN 1 ELSE 0 END
                ), 0) AS three_star,

                COALESCE(SUM(
                    CASE WHEN rating = 2 THEN 1 ELSE 0 END
                ), 0) AS two_star,

                COALESCE(SUM(
                    CASE WHEN rating = 1 THEN 1 ELSE 0 END
                ), 0) AS one_star

            FROM review
            WHERE product_id = #{productId}
            """)
    @Results({
            @Result(
                    column = "average_rating",
                    property = "averageRating"
            ),
            @Result(
                    column = "total_reviews",
                    property = "totalReviews"
            ),
            @Result(column = "five_star", property = "fiveStar"),
            @Result(column = "four_star", property = "fourStar"),
            @Result(column = "three_star", property = "threeStar"),
            @Result(column = "two_star", property = "twoStar"),
            @Result(column = "one_star", property = "oneStar")
    })
    ReviewSummaryResponse getProductSummary(
            @Param("productId") Long productId
    );


    // ========================================
    // UPDATE OWN REVIEW
    // ========================================

    @Update("""
            UPDATE review
            SET rating = #{rating},
                comment = #{comment},
                updated_at = CURRENT_TIMESTAMP
            WHERE id = #{id}
              AND reviewer_id = #{reviewerId}
            """)
    int updateReview(Review review);


    // ========================================
    // DELETE OWN REVIEW
    // ========================================

    @Delete("""
            DELETE FROM review
            WHERE id = #{id}
              AND reviewer_id = #{reviewerId}
            """)
    int deleteReview(
            @Param("id") Long id,
            @Param("reviewerId") Long reviewerId
    );
}