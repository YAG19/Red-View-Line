package com.productreview.review.service;

import com.productreview.review.dto.ReviewTimelineDto;
import com.productreview.review.model.Review;
import com.productreview.review.model.ReviewSource;
import com.productreview.review.model.ReviewTimeline;
import com.productreview.review.repository.ReviewRepository;
import com.productreview.review.repository.ReviewTimelineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewTimelineServiceTest {

    @Mock
    private ReviewTimelineRepository timelineRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewTimelineMapper timelineMapper;

    @InjectMocks
    private ReviewTimelineService timelineService;

    private Review testReview;
    private ReviewTimeline testTimeline;
    private ReviewTimelineDto testTimelineDto;
    private List<Review> testReviews;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();
        
        testReview = new Review();
        testReview.setId("review-123");
        testReview.setUserId("user-123");
        testReview.setProductId("product-123");
        testReview.setContent("Great product!");
        testReview.setRating(5);
        testReview.setReviewDate(now);
        testReview.setSource(ReviewSource.NATIVE);

        testTimeline = new ReviewTimeline("user-123", "product-123");
        testTimeline.setId("timeline-123");
        testTimeline.setReviewCount(1);
        testTimeline.setAverageRating(5.0);
        testTimeline.setFirstReviewDate(now);
        testTimeline.setLatestReviewDate(now);

        testTimelineDto = new ReviewTimelineDto("user-123", "product-123");
        testTimelineDto.setId("timeline-123");
        testTimelineDto.setReviewCount(1);
        testTimelineDto.setAverageRating(5.0);

        // Create multiple test reviews for aggregation testing
        testReviews = Arrays.asList(
            createReview("review-1", "user-1", "product-1", 4, now.minusDays(10)),
            createReview("review-2", "user-1", "product-1", 5, now.minusDays(5)),
            createReview("review-3", "user-2", "product-1", 3, now.minusDays(3)),
            createReview("review-4", "user-2", "product-1", 4, now.minusDays(1))
        );
    }

    private Review createReview(String id, String userId, String productId, int rating, LocalDateTime date) {
        Review review = new Review();
        review.setId(id);
        review.setUserId(userId);
        review.setProductId(productId);
        review.setContent("Review content");
        review.setRating(rating);
        review.setReviewDate(date);
        review.setSource(ReviewSource.NATIVE);
        return review;
    }

    @Test
    void getTimeline_ExistingTimeline_ReturnsTimelineDto() {
        // Given
        when(timelineRepository.findByUserIdAndProductId("user-123", "product-123"))
                .thenReturn(Optional.of(testTimeline));
        when(timelineMapper.toDto(testTimeline)).thenReturn(testTimelineDto);

        // When
        Optional<ReviewTimelineDto> result = timelineService.getTimeline("user-123", "product-123");

        // Then
        assertTrue(result.isPresent());
        assertEquals("timeline-123", result.get().getId());
        assertEquals("user-123", result.get().getUserId());
        assertEquals("product-123", result.get().getProductId());
        verify(timelineRepository).findByUserIdAndProductId("user-123", "product-123");
        verify(timelineMapper).toDto(testTimeline);
    }

    @Test
    void getTimeline_NonExistingTimeline_ReturnsEmpty() {
        // Given
        when(timelineRepository.findByUserIdAndProductId("user-123", "product-123"))
                .thenReturn(Optional.empty());

        // When
        Optional<ReviewTimelineDto> result = timelineService.getTimeline("user-123", "product-123");

        // Then
        assertFalse(result.isPresent());
        verify(timelineRepository).findByUserIdAndProductId("user-123", "product-123");
        verify(timelineMapper, never()).toDto(any());
    }

    @Test
    void updateTimelineForReview_ExistingTimeline_UpdatesAndSaves() {
        // Given
        when(timelineRepository.findByUserIdAndProductId("user-123", "product-123"))
                .thenReturn(Optional.of(testTimeline));
        when(reviewRepository.findByUserIdAndProductIdOrderByReviewDateAsc("user-123", "product-123"))
                .thenReturn(Arrays.asList(testReview));

        // When
        timelineService.updateTimelineForReview(testReview);

        // Then
        verify(timelineRepository).save(testTimeline);
        assertEquals(1, testTimeline.getReviewCount());
        assertEquals(5.0, testTimeline.getAverageRating());
    }

    @Test
    void updateTimelineForReview_NonExistingTimeline_CreatesNewAndSaves() {
        // Given
        when(timelineRepository.findByUserIdAndProductId("user-123", "product-123"))
                .thenReturn(Optional.empty());
        when(reviewRepository.findByUserIdAndProductIdOrderByReviewDateAsc("user-123", "product-123"))
                .thenReturn(Arrays.asList(testReview));

        // When
        timelineService.updateTimelineForReview(testReview);

        // Then
        verify(timelineRepository).save(any(ReviewTimeline.class));
        verify(reviewRepository).findByUserIdAndProductIdOrderByReviewDateAsc("user-123", "product-123");
    }

    @Test
    void getProductTimeline_WithReviews_ReturnsAggregatedTimeline() {
        // Given
        when(reviewRepository.findByProductIdOrderByReviewDateAsc("product-1"))
                .thenReturn(testReviews);

        // When
        Map<String, Object> result = timelineService.getProductTimeline("product-1");

        // Then
        assertNotNull(result);
        assertEquals("product-1", result.get("productId"));
        assertEquals(4, result.get("totalReviews"));
        assertEquals(2, result.get("uniqueUsers"));
        assertNotNull(result.get("userTimelines"));
        assertNotNull(result.get("aggregatedData"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> userTimelines = (List<Map<String, Object>>) result.get("userTimelines");
        assertEquals(2, userTimelines.size());
        
        verify(reviewRepository).findByProductIdOrderByReviewDateAsc("product-1");
    }

    @Test
    void getProductTimeline_NoReviews_ReturnsEmptyTimeline() {
        // Given
        when(reviewRepository.findByProductIdOrderByReviewDateAsc("product-1"))
                .thenReturn(Collections.emptyList());

        // When
        Map<String, Object> result = timelineService.getProductTimeline("product-1");

        // Then
        assertNotNull(result);
        assertEquals("product-1", result.get("productId"));
        assertEquals(0, result.get("totalReviews"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> userTimelines = (List<Map<String, Object>>) result.get("userTimelines");
        assertTrue(userTimelines.isEmpty());
        
        verify(reviewRepository).findByProductIdOrderByReviewDateAsc("product-1");
    }

    @Test
    void getMultiUserTimeline_WithFilters_ReturnsFilteredTimeline() {
        // Given
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(reviewRepository.findByProductIdAndDateRangeOrderByReviewDateAsc("product-1", startDate, endDate))
                .thenReturn(testReviews);

        // When
        Map<String, Object> result = timelineService.getMultiUserTimeline(
                "product-1", startDate, endDate, "rating", "desc");

        // Then
        assertNotNull(result);
        assertEquals("product-1", result.get("productId"));
        assertEquals(4, result.get("totalReviews"));
        assertEquals(2, result.get("uniqueUsers"));
        assertNotNull(result.get("filters"));
        assertNotNull(result.get("userTimelines"));
        assertNotNull(result.get("chronologicalData"));
        
        verify(reviewRepository).findByProductIdAndDateRangeOrderByReviewDateAsc("product-1", startDate, endDate);
    }

    @Test
    void getUserAllProductsTimeline_WithReviews_ReturnsUserTimeline() {
        // Given
        when(reviewRepository.findByUserIdOrderByReviewDateAsc("user-1"))
                .thenReturn(testReviews.subList(0, 2)); // Only user-1's reviews

        // When
        Map<String, Object> result = timelineService.getUserAllProductsTimeline("user-1");

        // Then
        assertNotNull(result);
        assertEquals("user-1", result.get("userId"));
        assertEquals(2, result.get("totalReviews"));
        assertEquals(1, result.get("uniqueProducts"));
        assertNotNull(result.get("productTimelines"));
        
        verify(reviewRepository).findByUserIdOrderByReviewDateAsc("user-1");
    }

    @Test
    void updateTimelineAfterReviewDeletion_WithRemainingReviews_UpdatesTimeline() {
        // Given
        when(timelineRepository.findByUserIdAndProductId("user-123", "product-123"))
                .thenReturn(Optional.of(testTimeline));
        when(reviewRepository.countByUserIdAndProductId("user-123", "product-123"))
                .thenReturn(1L);
        when(reviewRepository.findByUserIdAndProductIdOrderByReviewDateAsc("user-123", "product-123"))
                .thenReturn(Arrays.asList(testReview));

        // When
        timelineService.updateTimelineAfterReviewDeletion(testReview);

        // Then
        verify(timelineRepository).save(testTimeline);
        verify(timelineRepository, never()).delete(any());
    }

    @Test
    void updateTimelineAfterReviewDeletion_NoRemainingReviews_DeletesTimeline() {
        // Given
        when(timelineRepository.findByUserIdAndProductId("user-123", "product-123"))
                .thenReturn(Optional.of(testTimeline));
        when(reviewRepository.countByUserIdAndProductId("user-123", "product-123"))
                .thenReturn(0L);

        // When
        timelineService.updateTimelineAfterReviewDeletion(testReview);

        // Then
        verify(timelineRepository).delete(testTimeline);
        verify(timelineRepository, never()).save(any());
    }

    @Test
    void getProductTimeline_AggregatedDataContainsCorrectStatistics() {
        // Given
        when(reviewRepository.findByProductIdOrderByReviewDateAsc("product-1"))
                .thenReturn(testReviews);

        // When
        Map<String, Object> result = timelineService.getProductTimeline("product-1");

        // Then
        assertNotNull(result);
        @SuppressWarnings("unchecked")
        Map<String, Object> aggregatedData = (Map<String, Object>) result.get("aggregatedData");
        assertNotNull(aggregatedData);
        
        // Verify rating distribution exists
        assertTrue(aggregatedData.containsKey("ratingDistribution"));
        assertTrue(aggregatedData.containsKey("sourceBreakdown"));
        assertTrue(aggregatedData.containsKey("monthlyData"));
        assertTrue(aggregatedData.containsKey("overallAverageRating"));
        assertTrue(aggregatedData.containsKey("overallSentimentTrend"));
        
        verify(reviewRepository).findByProductIdOrderByReviewDateAsc("product-1");
    }

    @Test
    void getMultiUserTimeline_ChronologicalDataContainsCorrectStructure() {
        // Given
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(reviewRepository.findByProductIdAndDateRangeOrderByReviewDateAsc("product-1", startDate, endDate))
                .thenReturn(testReviews);

        // When
        Map<String, Object> result = timelineService.getMultiUserTimeline(
                "product-1", startDate, endDate, "reviewDate", "asc");

        // Then
        assertNotNull(result);
        @SuppressWarnings("unchecked")
        Map<String, Object> chronologicalData = (Map<String, Object>) result.get("chronologicalData");
        assertNotNull(chronologicalData);
        
        // Verify chronological structure
        assertTrue(chronologicalData.containsKey("dailyReviews"));
        assertTrue(chronologicalData.containsKey("timelineProgression"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> timelineProgression = (List<Map<String, Object>>) chronologicalData.get("timelineProgression");
        assertEquals(4, timelineProgression.size()); // Should match number of reviews
        
        verify(reviewRepository).findByProductIdAndDateRangeOrderByReviewDateAsc("product-1", startDate, endDate);
    }
}