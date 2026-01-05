package com.productreview.review.repository;

import com.productreview.review.model.ReviewTimeline;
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
public interface ReviewTimelineRepository extends JpaRepository<ReviewTimeline, String> {

    /**
     * Find timeline by user and product (unique combination)
     */
    Optional<ReviewTimeline> findByUserIdAndProductId(String userId, String productId);

    /**
     * Find timelines by user ID
     */
    Page<ReviewTimeline> findByUserIdOrderByLastUpdatedDesc(String userId, Pageable pageable);

    /**
     * Find timelines by product ID
     */
    Page<ReviewTimeline> findByProductIdOrderByLastUpdatedDesc(String productId, Pageable pageable);

    /**
     * Find timelines updated since a specific date
     */
    @Query("SELECT rt FROM ReviewTimeline rt WHERE rt.lastUpdated >= :since ORDER BY rt.lastUpdated DESC")
    List<ReviewTimeline> findTimelinesUpdatedSince(@Param("since") LocalDateTime since);

    /**
     * Find timelines with review count greater than specified value
     */
    @Query("SELECT rt FROM ReviewTimeline rt WHERE rt.reviewCount > :minCount ORDER BY rt.reviewCount DESC")
    Page<ReviewTimeline> findTimelinesWithMinimumReviews(@Param("minCount") Integer minCount, Pageable pageable);

    /**
     * Find timelines by sentiment trend
     */
    Page<ReviewTimeline> findBySentimentTrendOrderByLastUpdatedDesc(String sentimentTrend, Pageable pageable);

    /**
     * Find timelines with average rating in range
     */
    @Query("SELECT rt FROM ReviewTimeline rt WHERE rt.averageRating BETWEEN :minRating AND :maxRating ORDER BY rt.averageRating DESC")
    Page<ReviewTimeline> findByAverageRatingBetween(@Param("minRating") Double minRating, 
                                                  @Param("maxRating") Double maxRating, 
                                                  Pageable pageable);

    /**
     * Count timelines by user
     */
    @Query("SELECT COUNT(rt) FROM ReviewTimeline rt WHERE rt.userId = :userId")
    Long countByUserId(@Param("userId") String userId);

    /**
     * Count timelines by product
     */
    @Query("SELECT COUNT(rt) FROM ReviewTimeline rt WHERE rt.productId = :productId")
    Long countByProductId(@Param("productId") String productId);

    /**
     * Find most active timelines (by review count)
     */
    @Query("SELECT rt FROM ReviewTimeline rt ORDER BY rt.reviewCount DESC")
    Page<ReviewTimeline> findMostActiveTimelines(Pageable pageable);

    /**
     * Find recently updated timelines
     */
    @Query("SELECT rt FROM ReviewTimeline rt ORDER BY rt.lastUpdated DESC")
    Page<ReviewTimeline> findRecentlyUpdatedTimelines(Pageable pageable);

    /**
     * Find timelines that need updates (where last_updated is older than specified time)
     */
    @Query("SELECT rt FROM ReviewTimeline rt WHERE rt.lastUpdated < :threshold ORDER BY rt.lastUpdated ASC")
    List<ReviewTimeline> findTimelinesNeedingUpdate(@Param("threshold") LocalDateTime threshold);

    /**
     * Find timelines by date range of first review
     */
    @Query("SELECT rt FROM ReviewTimeline rt WHERE rt.firstReviewDate BETWEEN :startDate AND :endDate ORDER BY rt.firstReviewDate DESC")
    Page<ReviewTimeline> findByFirstReviewDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                    @Param("endDate") LocalDateTime endDate, 
                                                    Pageable pageable);

    /**
     * Find timelines by date range of latest review
     */
    @Query("SELECT rt FROM ReviewTimeline rt WHERE rt.latestReviewDate BETWEEN :startDate AND :endDate ORDER BY rt.latestReviewDate DESC")
    Page<ReviewTimeline> findByLatestReviewDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                     @Param("endDate") LocalDateTime endDate, 
                                                     Pageable pageable);

    /**
     * Get timeline statistics
     */
    @Query("SELECT " +
           "COUNT(rt) as totalTimelines, " +
           "AVG(rt.reviewCount) as avgReviewCount, " +
           "MAX(rt.reviewCount) as maxReviewCount, " +
           "AVG(rt.averageRating) as avgRating " +
           "FROM ReviewTimeline rt")
    Object[] getTimelineStatistics();
}