
package com.tetraxchange.review.mapper;

import com.tetraxchange.common.Review;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReviewMapper {

    @Insert("""
        INSERT INTO reviews
        (order_id, reviewer_id, reviewee_id, product_id,
         rating, comment, created_at, updated_at)
        VALUES
        (#{orderId}, #{reviewerId}, #{revieweeId}, #{productId},
         #{rating}, #{comment}, NOW(), NOW())
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertReview(Review review);

    @Select("""
        SELECT COUNT(*) > 0
        FROM reviews
        WHERE order_id = #{orderId}
          AND reviewer_id = #{reviewerId}
        """)
    boolean existsByOrderIdAndReviewerId(
            @Param("orderId") Long orderId,
            @Param("reviewerId") Long reviewerId
    );

    @Select("SELECT * FROM reviews WHERE id = #{id}")
    @Results(id = "reviewResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "orderId", column = "order_id"),
            @Result(property = "reviewerId", column = "reviewer_id"),
            @Result(property = "revieweeId", column = "reviewee_id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "rating", column = "rating"),
            @Result(property = "comment", column = "comment"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    Review findById(Long id);

    @Select("SELECT * FROM reviews ORDER BY id DESC")
    @ResultMap("reviewResultMap")
    List<Review> findAll();

    @Select("""
        SELECT * FROM reviews
        WHERE reviewee_id = #{userId}
        ORDER BY id DESC
        """)
    @ResultMap("reviewResultMap")
    List<Review> findByRevieweeId(Long userId);

    @Update("""
        UPDATE reviews
        SET rating = #{rating},
            comment = #{comment},
            updated_at = NOW()
        WHERE id = #{id}
        """)
    int updateReview(Review review);

    @Delete("DELETE FROM reviews WHERE id = #{id}")
    int deleteReview(Long id);
}
