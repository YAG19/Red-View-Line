package com.productreview.review.service;

import com.productreview.review.dto.ReviewTimelineDto;
import com.productreview.review.model.Review;
import com.productreview.review.model.ReviewTimeline;
import com.productreview.review.repository.ReviewRepository;
import com.productreview.review.repository.ReviewTimelineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewTimelineService {

    private static final Logger logger = LoggerFactory.getLogger(ReviewTimelineService.class);

    private final ReviewTimelineRepository timelineRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewTimelineMapper timelineMapper;

    @Autowired
    public ReviewTimelineService(ReviewTimelineRepository timelineRepository,
                               ReviewRepository reviewRepository,
                               ReviewTimelineMapper timelineMapper) {
        this.timelineRepository = timelineRepository;
        this.reviewRepository = reviewRepository;
        this.timelineMapper = timelineMapper;
    }

    /**
     * Get or create timeline for user and product
     */
    @Cacheable(value = "review-timelines", key = "#userId + '_' + #productId")
    @Transactional(readOnly = true)
    public Optional<ReviewTimelineDto> getTimeline(String userId, String productId) {
        logger.debug("Fetching timeline for user: {} and product: {}", userId, productId);
        
        return timelineRepository.findByUserIdAndProductId(userId, productId)
                .map(timelineMapper::toDto);
    }

    /**
     * Get multi-user timeline for a product (aggregated across all users)
     */
    @Cacheable(value = "product-timelines", key = "#productId")
    @Transactional(readOnly = true)
    public Map<String, Object> getProductTimeline(String productId) {
        logger.debug("Fetching product timeline for product: {}", productId);
        
        List<Review> allReviews = reviewRepository.findByProductIdOrderByReviewDateAsc(productId);
        
        if (allReviews.isEmpty()) {
            return Map.of(
                "productId", productId,
                "totalReviews", 0,
                "userTimelines", Collections.emptyList(),
                "aggregatedData", Map.of()
            );
        }
        
        // Group reviews by user
        Map<String, List<Review>> reviewsByUser = allReviews.stream()
                .collect(Collectors.groupingBy(Review::getUserId));
        
        // Create individual user timelines
        List<Map<String, Object>> userTimelines = reviewsByUser.entrySet().stream()
                .map(entry -> createUserTimelineData(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> ((Long) b.get("reviewCount")).compareTo((Long) a.get("reviewCount")))
                .collect(Collectors.toList());
        
        // Create aggregated data
        Map<String, Object> aggregatedData = createAggregatedTimelineData(allReviews);
        
        return Map.of(
            "productId", productId,
            "totalReviews", allReviews.size(),
            "uniqueUsers", reviewsByUser.size(),
            "firstReviewDate", allReviews.get(0).getReviewDate(),
            "latestReviewDate", allReviews.get(allReviews.size() - 1).getReviewDate(),
            "userTimelines", userTimelines,
            "aggregatedData", aggregatedData
        );
    }

    /**
     * Get multi-user timeline with chronological sorting and filtering
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getMultiUserTimeline(String productId, 
                                                    LocalDateTime startDate, 
                                                    LocalDateTime endDate,
                                                    String sortBy,
                                                    String sortDirection) {
        logger.debug("Fetching multi-user timeline for product: {} with filters", productId);
        
        List<Review> filteredReviews = reviewRepository.findByProductIdAndDateRangeOrderByReviewDateAsc(
                productId, startDate, endDate);
        
        if (filteredReviews.isEmpty()) {
            return Map.of(
                "productId", productId,
                "totalReviews", 0,
                "filters", Map.of(
                    "startDate", startDate,
                    "endDate", endDate,
                    "sortBy", sortBy,
                    "sortDirection", sortDirection
                ),
                "userTimelines", Collections.emptyList()
            );
        }
        
        // Sort reviews based on criteria
        List<Review> sortedReviews = sortReviewsChronologically(filteredReviews, sortBy, sortDirection);
        
        // Group by user and create timelines
        Map<String, List<Review>> reviewsByUser = sortedReviews.stream()
                .collect(Collectors.groupingBy(Review::getUserId));
        
        List<Map<String, Object>> userTimelines = reviewsByUser.entrySet().stream()
                .map(entry -> createUserTimelineData(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
        
        // Apply secondary sorting to user timelines
        userTimelines = sortUserTimelines(userTimelines, sortBy, sortDirection);
        
        return Map.of(
            "productId", productId,
            "totalReviews", sortedReviews.size(),
            "uniqueUsers", reviewsByUser.size(),
            "filters", Map.of(
                "startDate", startDate,
                "endDate", endDate,
                "sortBy", sortBy,
                "sortDirection", sortDirection
            ),
            "userTimelines", userTimelines,
            "chronologicalData", createChronologicalAggregation(sortedReviews)
        );
    }

    /**
     * Get individual user's timeline across all products
     */
    @Cacheable(value = "user-all-timelines", key = "#userId")
    @Transactional(readOnly = true)
    public Map<String, Object> getUserAllProductsTimeline(String userId) {
        logger.debug("Fetching timeline for user: {} across all products", userId);
        
        List<Review> userReviews = reviewRepository.findByUserIdOrderByReviewDateAsc(userId);
        
        if (userReviews.isEmpty()) {
            return Map.of(
                "userId", userId,
                "totalReviews", 0,
                "productTimelines", Collections.emptyList()
            );
        }
        
        // Group reviews by product
        Map<String, List<Review>> reviewsByProduct = userReviews.stream()
                .collect(Collectors.groupingBy(Review::getProductId));
        
        // Create product timelines
        List<Map<String, Object>> productTimelines = reviewsByProduct.entrySet().stream()
                .map(entry -> createProductTimelineData(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> ((Long) b.get("reviewCount")).compareTo((Long) a.get("reviewCount")))
                .collect(Collectors.toList());
        
        return Map.of(
            "userId", userId,
            "totalReviews", userReviews.size(),
            "uniqueProducts", reviewsByProduct.size(),
            "firstReviewDate", userReviews.get(0).getReviewDate(),
            "latestReviewDate", userReviews.get(userReviews.size() - 1).getReviewDate(),
            "productTimelines", productTimelines
        );
    }

    /**
     * Update timeline when a review is added or modified
     */
    @CacheEvict(value = "review-timelines", key = "#review.userId + '_' + #review.productId")
    public void updateTimelineForReview(Review review) {
        logger.debug("Updating timeline for review: {}", review.getId());
        
        ReviewTimeline timeline = timelineRepository.findByUserIdAndProductId(review.getUserId(), review.getProductId())
                .orElse(new ReviewTimeline(review.getUserId(), review.getProductId()));
        
        // Recalculate timeline data
        recalculateTimelineData(timeline);
        
        timelineRepository.save(timeline);
        logger.debug("Timeline updated for user: {} and product: {}", review.getUserId(), review.getProductId());
    }

    /**
     * Update timeline when a review is deleted
     */
    @CacheEvict(value = "review-timelines", key = "#review.userId + '_' + #review.productId")
    public void updateTimelineAfterReviewDeletion(Review review) {
        logger.debug("Updating timeline after review deletion: {}", review.getId());
        
        Optional<ReviewTimeline> timelineOpt = timelineRepository.findByUserIdAndProductId(
                review.getUserId(), review.getProductId());
        
        if (timelineOpt.isPresent()) {
            ReviewTimeline timeline = timelineOpt.get();
            
            // Check if there are any remaining reviews
            Long remainingReviews = reviewRepository.countByUserIdAndProductId(
                    review.getUserId(), review.getProductId());
            
            if (remainingReviews == 0) {
                // Delete timeline if no reviews remain
                timelineRepository.delete(timeline);
                logger.debug("Timeline deleted for user: {} and product: {} (no remaining reviews)", 
                           review.getUserId(), review.getProductId());
            } else {
                // Recalculate timeline data
                recalculateTimelineData(timeline);
                timelineRepository.save(timeline);
                logger.debug("Timeline recalculated after review deletion for user: {} and product: {}", 
                           review.getUserId(), review.getProductId());
            }
        }
    }

    private void recalculateTimelineData(ReviewTimeline timeline) {
        List<Review> reviews = reviewRepository.findByUserIdAndProductIdOrderByReviewDateAsc(
                timeline.getUserId(), timeline.getProductId());
        
        if (reviews.isEmpty()) {
            // Reset timeline data
            timeline.setReviewCount(0);
            timeline.setAverageRating(null);
            timeline.setFirstReviewDate(null);
            timeline.setLatestReviewDate(null);
            timeline.setSentimentTrend(null);
            timeline.setTimelineData(null);
            return;
        }
        
        // Calculate basic statistics
        timeline.setReviewCount(reviews.size());
        timeline.setFirstReviewDate(reviews.get(0).getReviewDate());
        timeline.setLatestReviewDate(reviews.get(reviews.size() - 1).getReviewDate());
        
        // Calculate average rating
        double averageRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        timeline.setAverageRating(averageRating);
        
        // Calculate sentiment trend (simplified)
        String sentimentTrend = calculateSentimentTrend(reviews);
        timeline.setSentimentTrend(sentimentTrend);
        
        // Build timeline data
        Map<String, Object> timelineData = buildTimelineData(reviews);
        timeline.setTimelineData(timelineData);
        
        // Update last modified timestamp
        timeline.setLastUpdated(LocalDateTime.now());
    }

    private String calculateSentimentTrend(List<Review> reviews) {
        if (reviews.size() < 2) {
            return "STABLE";
        }
        
        // Simple trend calculation based on rating changes
        int firstHalfAvg = reviews.subList(0, reviews.size() / 2).stream()
                .mapToInt(Review::getRating)
                .sum() / (reviews.size() / 2);
        
        int secondHalfAvg = reviews.subList(reviews.size() / 2, reviews.size()).stream()
                .mapToInt(Review::getRating)
                .sum() / (reviews.size() - reviews.size() / 2);
        
        if (secondHalfAvg > firstHalfAvg) {
            return "IMPROVING";
        } else if (secondHalfAvg < firstHalfAvg) {
            return "DECLINING";
        } else {
            return "STABLE";
        }
    }

    private Map<String, Object> buildTimelineData(List<Review> reviews) {
        Map<String, Object> data = new HashMap<>();
        
        // Add review progression data
        data.put("reviewProgression", reviews.stream()
                .map(review -> Map.of(
                        "date", review.getReviewDate(),
                        "rating", review.getRating(),
                        "source", review.getSource().name()
                ))
                .toList());
        
        // Add rating distribution
        Map<Integer, Long> ratingDistribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            final int rating = i;
            long count = reviews.stream()
                    .mapToInt(Review::getRating)
                    .filter(r -> r == rating)
                    .count();
            ratingDistribution.put(rating, count);
        }
        data.put("ratingDistribution", ratingDistribution);
        
        // Add source breakdown
        Map<String, Long> sourceBreakdown = reviews.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        review -> review.getSource().name(),
                        java.util.stream.Collectors.counting()
                ));
        data.put("sourceBreakdown", sourceBreakdown);
        
        return data;
    }

    /**
     * Create user timeline data for multi-user views
     */
    private Map<String, Object> createUserTimelineData(String userId, List<Review> reviews) {
        Map<String, Object> userData = new HashMap<>();
        
        userData.put("userId", userId);
        userData.put("reviewCount", (long) reviews.size());
        userData.put("firstReviewDate", reviews.get(0).getReviewDate());
        userData.put("latestReviewDate", reviews.get(reviews.size() - 1).getReviewDate());
        
        // Calculate average rating
        double avgRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        userData.put("averageRating", avgRating);
        
        // Calculate sentiment trend
        userData.put("sentimentTrend", calculateSentimentTrend(reviews));
        
        // Add review progression
        userData.put("reviewProgression", reviews.stream()
                .map(review -> Map.of(
                    "date", review.getReviewDate(),
                    "rating", review.getRating(),
                    "source", review.getSource().name(),
                    "reviewId", review.getId()
                ))
                .toList());
        
        return userData;
    }

    /**
     * Create product timeline data for user views
     */
    private Map<String, Object> createProductTimelineData(String productId, List<Review> reviews) {
        Map<String, Object> productData = new HashMap<>();
        
        productData.put("productId", productId);
        productData.put("reviewCount", (long) reviews.size());
        productData.put("firstReviewDate", reviews.get(0).getReviewDate());
        productData.put("latestReviewDate", reviews.get(reviews.size() - 1).getReviewDate());
        
        // Calculate average rating
        double avgRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        productData.put("averageRating", avgRating);
        
        // Calculate sentiment trend
        productData.put("sentimentTrend", calculateSentimentTrend(reviews));
        
        // Add source breakdown
        Map<String, Long> sourceBreakdown = reviews.stream()
                .collect(Collectors.groupingBy(
                    review -> review.getSource().name(),
                    Collectors.counting()
                ));
        productData.put("sourceBreakdown", sourceBreakdown);
        
        return productData;
    }

    /**
     * Create aggregated timeline data for product views
     */
    private Map<String, Object> createAggregatedTimelineData(List<Review> allReviews) {
        Map<String, Object> aggregatedData = new HashMap<>();
        
        // Rating distribution
        Map<Integer, Long> ratingDistribution = allReviews.stream()
                .collect(Collectors.groupingBy(
                    Review::getRating,
                    Collectors.counting()
                ));
        aggregatedData.put("ratingDistribution", ratingDistribution);
        
        // Source breakdown
        Map<String, Long> sourceBreakdown = allReviews.stream()
                .collect(Collectors.groupingBy(
                    review -> review.getSource().name(),
                    Collectors.counting()
                ));
        aggregatedData.put("sourceBreakdown", sourceBreakdown);
        
        // Monthly aggregation
        Map<String, Object> monthlyData = allReviews.stream()
                .collect(Collectors.groupingBy(
                    review -> review.getReviewDate().getYear() + "-" + 
                             String.format("%02d", review.getReviewDate().getMonthValue()),
                    Collectors.collectingAndThen(
                        Collectors.toList(),
                        monthlyReviews -> {
                            double avgRating = monthlyReviews.stream()
                                    .mapToInt(Review::getRating)
                                    .average()
                                    .orElse(0.0);
                            return Map.of(
                                "count", monthlyReviews.size(),
                                "averageRating", avgRating,
                                "reviews", monthlyReviews.stream()
                                        .map(r -> Map.of(
                                            "id", r.getId(),
                                            "rating", r.getRating(),
                                            "date", r.getReviewDate()
                                        ))
                                        .toList()
                            );
                        }
                    )
                ));
        aggregatedData.put("monthlyData", monthlyData);
        
        // Overall statistics
        double overallAvgRating = allReviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        aggregatedData.put("overallAverageRating", overallAvgRating);
        aggregatedData.put("overallSentimentTrend", calculateSentimentTrend(allReviews));
        
        return aggregatedData;
    }

    /**
     * Create chronological aggregation for timeline views
     */
    private Map<String, Object> createChronologicalAggregation(List<Review> reviews) {
        Map<String, Object> chronologicalData = new HashMap<>();
        
        // Daily aggregation
        Map<String, List<Map<String, Object>>> dailyReviews = reviews.stream()
                .collect(Collectors.groupingBy(
                    review -> review.getReviewDate().toLocalDate().toString(),
                    Collectors.mapping(
                        review -> Map.of(
                            "id", review.getId(),
                            "userId", review.getUserId(),
                            "rating", review.getRating(),
                            "source", review.getSource().name(),
                            "time", review.getReviewDate().toLocalTime()
                        ),
                        Collectors.toList()
                    )
                ));
        
        chronologicalData.put("dailyReviews", dailyReviews);
        
        // Timeline progression with sentiment analysis
        List<Map<String, Object>> timelineProgression = new ArrayList<>();
        for (int i = 0; i < reviews.size(); i++) {
            Review review = reviews.get(i);
            Map<String, Object> progressionPoint = new HashMap<>();
            progressionPoint.put("sequence", i + 1);
            progressionPoint.put("reviewId", review.getId());
            progressionPoint.put("userId", review.getUserId());
            progressionPoint.put("rating", review.getRating());
            progressionPoint.put("date", review.getReviewDate());
            progressionPoint.put("source", review.getSource().name());
            
            // Calculate rolling average
            int windowSize = Math.min(5, i + 1);
            double rollingAvg = reviews.subList(Math.max(0, i - windowSize + 1), i + 1)
                    .stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0.0);
            progressionPoint.put("rollingAverage", rollingAvg);
            
            timelineProgression.add(progressionPoint);
        }
        
        chronologicalData.put("timelineProgression", timelineProgression);
        
        return chronologicalData;
    }

    /**
     * Sort reviews chronologically with various sorting options
     */
    private List<Review> sortReviewsChronologically(List<Review> reviews, String sortBy, String sortDirection) {
        Comparator<Review> comparator;
        
        switch (sortBy.toLowerCase()) {
            case "rating":
                comparator = Comparator.comparingInt(Review::getRating);
                break;
            case "date":
            case "reviewdate":
                comparator = Comparator.comparing(Review::getReviewDate);
                break;
            case "source":
                comparator = Comparator.comparing(review -> review.getSource().name());
                break;
            case "user":
                comparator = Comparator.comparing(Review::getUserId);
                break;
            default:
                comparator = Comparator.comparing(Review::getReviewDate);
        }
        
        if ("desc".equalsIgnoreCase(sortDirection)) {
            comparator = comparator.reversed();
        }
        
        return reviews.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Sort user timelines based on various criteria
     */
    private List<Map<String, Object>> sortUserTimelines(List<Map<String, Object>> userTimelines, 
                                                       String sortBy, 
                                                       String sortDirection) {
        Comparator<Map<String, Object>> comparator;
        
        switch (sortBy.toLowerCase()) {
            case "reviewcount":
                comparator = Comparator.comparing((Map<String, Object> timeline) -> {
                    Object count = timeline.get("reviewCount");
                    return count instanceof Long ? (Long) count : ((Integer) count).longValue();
                });
                break;
            case "averagerating":
                comparator = Comparator.comparing((Map<String, Object> timeline) -> (Double) timeline.get("averageRating"));
                break;
            case "firstreviewdate":
                comparator = Comparator.comparing((Map<String, Object> timeline) -> (LocalDateTime) timeline.get("firstReviewDate"));
                break;
            case "latestreviewdate":
                comparator = Comparator.comparing((Map<String, Object> timeline) -> (LocalDateTime) timeline.get("latestReviewDate"));
                break;
            default:
                comparator = Comparator.comparing((Map<String, Object> timeline) -> {
                    Object count = timeline.get("reviewCount");
                    return count instanceof Long ? (Long) count : ((Integer) count).longValue();
                });
        }
        
        if ("desc".equalsIgnoreCase(sortDirection)) {
            comparator = comparator.reversed();
        }
        
        return userTimelines.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }
}