package com.productreview.review.integration;

import com.productreview.review.dto.ReviewDto;
import com.productreview.review.model.Review;
import com.productreview.review.model.ReviewSource;
import com.productreview.review.repository.ReviewRepository;
import com.productreview.review.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ReviewCreationIntegrationTest {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ReviewRepository reviewRepository;

    @BeforeEach
    void setUp() {
        reviewRepository.deleteAll();
    }

    @Test
    void testNativeReviewCreation() {
        // Create a native review
        ReviewDto reviewDto = new ReviewDto();
        reviewDto.setUserId("user123");
        reviewDto.setProductId("product456");
        reviewDto.setContent("This is a great product! I've been using it for months and it works perfectly.");
        reviewDto.setRating(5);
        reviewDto.setSource(ReviewSource.NATIVE);
        reviewDto.setReviewDate(LocalDateTime.now().minusDays(1));

        ReviewDto createdReview = reviewService.createReview(reviewDto);

        assertNotNull(createdReview);
        assertNotNull(createdReview.getId());
        assertEquals("user123", createdReview.getUserId());
        assertEquals("product456", createdReview.getProductId());
        assertEquals(5, createdReview.getRating());
        assertEquals(ReviewSource.NATIVE, createdReview.getSource());

        // Verify it was saved to database
        var savedReview = reviewRepository.findById(createdReview.getId());
        assertTrue(savedReview.isPresent());
        assertEquals("This is a great product! I've been using it for months and it works perfectly.", 
                     savedReview.get().getContent());
    }

    @Test
    void testRedditReviewCreation() {
        // Create a Reddit review
        ReviewDto reviewDto = new ReviewDto();
        reviewDto.setUserId("user789");
        reviewDto.setProductId("product123");
        reviewDto.setContent("Posted this on Reddit: The product is okay, but has some issues with battery life.");
        reviewDto.setRating(3);
        reviewDto.setSource(ReviewSource.REDDIT);
        reviewDto.setReviewDate(LocalDateTime.now().minusDays(2));
        reviewDto.setExternalId("reddit_post_abc123");
        reviewDto.setExternalUrl("https://reddit.com/r/reviews/comments/abc123");

        ReviewDto createdReview = reviewService.createReview(reviewDto);

        assertNotNull(createdReview);
        assertEquals(ReviewSource.REDDIT, createdReview.getSource());
        assertEquals("reddit_post_abc123", createdReview.getExternalId());
        assertEquals("https://reddit.com/r/reviews/comments/abc123", createdReview.getExternalUrl());
    }

    @Test
    void testGetReviewsByProduct() {
        // Create multiple reviews for the same product
        String productId = "product999";
        
        ReviewDto review1 = createTestReview("user1", productId, "First review", 4, ReviewSource.NATIVE);
        ReviewDto review2 = createTestReview("user2", productId, "Second review", 5, ReviewSource.REDDIT);
        ReviewDto review3 = createTestReview("user3", productId, "Third review", 3, ReviewSource.NATIVE);

        reviewService.createReview(review1);
        reviewService.createReview(review2);
        reviewService.createReview(review3);

        Page<ReviewDto> productReviews = reviewService.getReviewsByProductId(productId, 0, 10, "reviewDate", "desc");

        assertEquals(3, productReviews.getTotalElements());
        
        // Verify all reviews are for the correct product
        productReviews.getContent().forEach(review -> assertEquals(productId, review.getProductId()));
    }

    @Test
    void testGetReviewsByUser() {
        // Create multiple reviews for the same user
        String userId = "user555";
        
        ReviewDto review1 = createTestReview(userId, "product1", "User's first review", 4, ReviewSource.NATIVE);
        ReviewDto review2 = createTestReview(userId, "product2", "User's second review", 5, ReviewSource.REDDIT);

        reviewService.createReview(review1);
        reviewService.createReview(review2);

        Page<ReviewDto> userReviews = reviewService.getReviewsByUserId(userId, 0, 10, "reviewDate", "desc");

        assertEquals(2, userReviews.getTotalElements());
        
        // Verify all reviews are from the correct user
        userReviews.getContent().forEach(review -> assertEquals(userId, review.getUserId()));
    }

    @Test
    void testDatabaseConnectivity() {
        // Test basic database operations
        Review review = new Review();
        review.setUserId("dbtest");
        review.setProductId("dbproduct");
        review.setContent("Database connectivity test review");
        review.setRating(4);
        review.setSource(ReviewSource.NATIVE);
        review.setReviewDate(LocalDateTime.now());

        Review savedReview = reviewRepository.save(review);
        assertNotNull(savedReview.getId());

        var foundReview = reviewRepository.findById(savedReview.getId());
        assertTrue(foundReview.isPresent());
        assertEquals("Database connectivity test review", foundReview.get().getContent());

        reviewRepository.delete(savedReview);
        var deletedReview = reviewRepository.findById(savedReview.getId());
        assertFalse(deletedReview.isPresent());
    }

    private ReviewDto createTestReview(String userId, String productId, String content, int rating, ReviewSource source) {
        ReviewDto reviewDto = new ReviewDto();
        reviewDto.setUserId(userId);
        reviewDto.setProductId(productId);
        reviewDto.setContent(content);
        reviewDto.setRating(rating);
        reviewDto.setSource(source);
        reviewDto.setReviewDate(LocalDateTime.now().minusDays(1));
        
        if (source == ReviewSource.REDDIT) {
            reviewDto.setExternalId("reddit_" + System.currentTimeMillis());
            reviewDto.setExternalUrl("https://reddit.com/r/test/" + System.currentTimeMillis());
        }
        
        return reviewDto;
    }
}