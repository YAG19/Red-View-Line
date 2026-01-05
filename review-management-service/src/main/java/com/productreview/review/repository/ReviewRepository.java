package com.productreview.review.repository;

import com.productreview.review.model.Review;
import com.productreview.review.model.ReviewSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, String> {

    /**
     * Find reviews by user ID
     */
    Page<Review> findByUserIdOrderByReviewDateDesc(String userId, Pageable pageable);

    /**
     * Find reviews by product ID
     */
    Page<Review> findByProductIdOrderByReviewDateDesc(String productId, Pageable pageable);

    /**
     * Find reviews by user and product
     */
    List<Review> findByUserIdAndProductIdOrderByReviewDateAsc(String userId, String productId);

    /**
     * Find reviews by source
     */
    Page<Review> findBySourceOrderByReviewDateDesc(ReviewSource source, Pageable pageable);

    /**
     * Find reviews by user and source
     */
    Page<Review> findByUserIdAndSourceOrderByReviewDateDesc(String userId, ReviewSource source, Pageable pageable);

    /**
     * Find reviews by product and source
     */
    Page<Review> findByProductIdAndSourceOrderByReviewDateDesc(String productId, ReviewSource source, Pageable pageable);

    /**
     * Find reviews by rating
     */
    Page<Review> findByRatingOrderByReviewDateDesc(Integer rating, Pageable pageable);

    /**
     * Find reviews by rating range
     */
    @Query("SELECT r FROM Review r WHERE r.rating BETWEEN :minRating AND :maxRating ORDER BY r.reviewDate DESC")
    Page<Review> findByRatingBetween(@Param("minRating") Integer minRating, 
                                   @Param("maxRating") Integer maxRating, 
                                   Pageable pageable);

    /**
     * Find reviews by date range
     */
    @Query("SELECT r FROM Review r WHERE r.reviewDate BETWEEN :startDate AND :endDate ORDER BY r.reviewDate DESC")
    Page<Review> findByReviewDateBetween(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate, 
                                       Pageable pageable);

    /**
     * Find flagged reviews
     */
    Page<Review> findByIsFlaggedTrueOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Find verified reviews
     */
    Page<Review> findByIsVerifiedTrueOrderByReviewDateDesc(Pageable pageable);

    /**
     * Find review by external ID and source
     */
    Optional<Review> findByExternalIdAndSource(String externalId, ReviewSource source);

    /**
     * Count reviews by user
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.userId = :userId")
    Long countByUserId(@Param("userId") String userId);

    /**
     * Count reviews by product
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.productId = :productId")
    Long countByProductId(@Param("productId") String productId);

    /**
     * Count reviews by user and product
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.userId = :userId AND r.productId = :productId")
    Long countByUserIdAndProductId(@Param("userId") String userId, @Param("productId") String productId);

    /**
     * Get average rating for a product
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.productId = :productId")
    Double getAverageRatingByProductId(@Param("productId") String productId);

    /**
     * Get average rating for a product by user
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.userId = :userId AND r.productId = :productId")
    Double getAverageRatingByUserIdAndProductId(@Param("userId") String userId, @Param("productId") String productId);

    /**
     * Find latest review by user and product
     */
    @Query("SELECT r FROM Review r WHERE r.userId = :userId AND r.productId = :productId ORDER BY r.reviewDate DESC LIMIT 1")
    Optional<Review> findLatestByUserIdAndProductId(@Param("userId") String userId, @Param("productId") String productId);

    /**
     * Find earliest review by user and product
     */
    @Query("SELECT r FROM Review r WHERE r.userId = :userId AND r.productId = :productId ORDER BY r.reviewDate ASC LIMIT 1")
    Optional<Review> findEarliestByUserIdAndProductId(@Param("userId") String userId, @Param("productId") String productId);

    /**
     * Search reviews by content
     */
    @Query("SELECT r FROM Review r WHERE LOWER(r.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY r.reviewDate DESC")
    Page<Review> searchByContent(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find reviews that need sentiment analysis (where sentiment_data is null)
     */
    @Query("SELECT r FROM Review r WHERE r.sentimentData IS NULL ORDER BY r.createdAt ASC")
    List<Review> findReviewsNeedingSentimentAnalysis(Pageable pageable);

    /**
     * Find recent reviews for timeline updates
     */
    @Query("SELECT r FROM Review r WHERE r.createdAt >= :since ORDER BY r.createdAt DESC")
    List<Review> findRecentReviews(@Param("since") LocalDateTime since);

    /**
     * Find all reviews for a product ordered by date (for timeline aggregation)
     */
    @Query("SELECT r FROM Review r WHERE r.productId = :productId ORDER BY r.reviewDate ASC")
    List<Review> findByProductIdOrderByReviewDateAsc(@Param("productId") String productId);

    /**
     * Find all reviews for a product within date range ordered by date
     */
    @Query("SELECT r FROM Review r WHERE r.productId = :productId AND r.reviewDate BETWEEN :startDate AND :endDate ORDER BY r.reviewDate ASC")
    List<Review> findByProductIdAndDateRangeOrderByReviewDateAsc(@Param("productId") String productId,
                                                               @Param("startDate") LocalDateTime startDate,
                                                               @Param("endDate") LocalDateTime endDate);

    /**
     * Find all reviews for a user ordered by date (for user timeline aggregation)
     */
    @Query("SELECT r FROM Review r WHERE r.userId = :userId ORDER BY r.reviewDate ASC")
    List<Review> findByUserIdOrderByReviewDateAsc(@Param("userId") String userId);
}