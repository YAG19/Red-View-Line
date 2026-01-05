package com.productreview.review.controller;

import com.productreview.review.dto.ReviewDto;
import com.productreview.review.dto.ReviewTimelineDto;
import com.productreview.review.service.ReviewService;
import com.productreview.review.service.ReviewTimelineService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ReviewController {

    private static final Logger logger = LoggerFactory.getLogger(ReviewController.class);

    private final ReviewService reviewService;
    private final ReviewTimelineService timelineService;

    @Autowired
    public ReviewController(ReviewService reviewService, ReviewTimelineService timelineService) {
        this.reviewService = reviewService;
        this.timelineService = timelineService;
    }

    /**
     * Create a new review
     */
    @PostMapping
    public ResponseEntity<ReviewDto> createReview(@Valid @RequestBody ReviewDto reviewDto) {
        logger.info("Creating new review for user: {} and product: {}", reviewDto.getUserId(), reviewDto.getProductId());
        
        try {
            ReviewDto createdReview = reviewService.createReview(reviewDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
        } catch (IllegalArgumentException e) {
            logger.warn("Review validation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error creating review", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get review by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReviewDto> getReview(@PathVariable String id) {
        logger.debug("Fetching review with ID: {}", id);
        
        return reviewService.getReviewById(id)
                .map(review -> ResponseEntity.ok().body(review))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update an existing review
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReviewDto> updateReview(@PathVariable String id, 
                                                 @Valid @RequestBody ReviewDto reviewDto) {
        logger.info("Updating review with ID: {}", id);
        
        try {
            return reviewService.updateReview(id, reviewDto)
                    .map(review -> ResponseEntity.ok().body(review))
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            logger.warn("Review update validation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error updating review: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete a review
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable String id) {
        logger.info("Deleting review with ID: {}", id);
        
        boolean deleted = reviewService.deleteReview(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    /**
     * Get reviews by user ID
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<ReviewDto>> getReviewsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "reviewDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        logger.debug("Fetching reviews for user: {}", userId);
        
        try {
            Page<ReviewDto> reviews = reviewService.getReviewsByUserId(userId, page, size, sortBy, sortDirection);
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            logger.error("Error fetching reviews for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get reviews by product ID
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<Page<ReviewDto>> getReviewsByProduct(
            @PathVariable String productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "reviewDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        logger.debug("Fetching reviews for product: {}", productId);
        
        try {
            Page<ReviewDto> reviews = reviewService.getReviewsByProductId(productId, page, size, sortBy, sortDirection);
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            logger.error("Error fetching reviews for product: {}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get review timeline for user and product
     */
    @GetMapping("/timeline/{userId}/{productId}")
    public ResponseEntity<ReviewTimelineDto> getReviewTimeline(@PathVariable String userId, 
                                                              @PathVariable String productId) {
        logger.debug("Fetching review timeline for user: {} and product: {}", userId, productId);
        
        return timelineService.getTimeline(userId, productId)
                .map(timeline -> ResponseEntity.ok().body(timeline))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get reviews for user and product (timeline view)
     */
    @GetMapping("/timeline/{userId}/{productId}/reviews")
    public ResponseEntity<List<ReviewDto>> getTimelineReviews(@PathVariable String userId, 
                                                             @PathVariable String productId) {
        logger.debug("Fetching timeline reviews for user: {} and product: {}", userId, productId);
        
        try {
            List<ReviewDto> reviews = reviewService.getReviewsByUserAndProduct(userId, productId);
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            logger.error("Error fetching timeline reviews for user: {} and product: {}", userId, productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Flag a review
     */
    @PostMapping("/{id}/flag")
    public ResponseEntity<Void> flagReview(@PathVariable String id, 
                                          @RequestBody Map<String, String> request) {
        logger.info("Flagging review with ID: {}", id);
        
        String reason = request.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        boolean flagged = reviewService.flagReview(id, reason);
        return flagged ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    /**
     * Verify a review
     */
    @PostMapping("/{id}/verify")
    public ResponseEntity<Void> verifyReview(@PathVariable String id) {
        logger.info("Verifying review with ID: {}", id);
        
        boolean verified = reviewService.verifyReview(id);
        return verified ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    /**
     * Mark review as helpful
     */
    @PostMapping("/{id}/helpful")
    public ResponseEntity<Void> markReviewHelpful(@PathVariable String id) {
        logger.debug("Marking review as helpful: {}", id);
        
        boolean marked = reviewService.markReviewHelpful(id);
        return marked ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    /**
     * Mark review as unhelpful
     */
    @PostMapping("/{id}/unhelpful")
    public ResponseEntity<Void> markReviewUnhelpful(@PathVariable String id) {
        logger.debug("Marking review as unhelpful: {}", id);
        
        boolean marked = reviewService.markReviewUnhelpful(id);
        return marked ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    /**
     * Get review statistics for a product
     */
    @GetMapping("/product/{productId}/statistics")
    public ResponseEntity<ReviewService.ReviewStatistics> getProductReviewStatistics(@PathVariable String productId) {
        logger.debug("Fetching review statistics for product: {}", productId);
        
        try {
            ReviewService.ReviewStatistics statistics = reviewService.getProductReviewStatistics(productId);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            logger.error("Error fetching review statistics for product: {}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get multi-user timeline for a product
     */
    @GetMapping("/timeline/product/{productId}")
    public ResponseEntity<Map<String, Object>> getProductTimeline(@PathVariable String productId) {
        logger.debug("Fetching product timeline for product: {}", productId);
        
        try {
            Map<String, Object> timeline = timelineService.getProductTimeline(productId);
            return ResponseEntity.ok(timeline);
        } catch (Exception e) {
            logger.error("Error fetching product timeline for product: {}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get multi-user timeline with filters and sorting
     */
    @GetMapping("/timeline/product/{productId}/multi")
    public ResponseEntity<Map<String, Object>> getMultiUserTimeline(
            @PathVariable String productId,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate,
            @RequestParam(defaultValue = "reviewDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        logger.debug("Fetching multi-user timeline for product: {} with filters", productId);
        
        try {
            Map<String, Object> timeline = timelineService.getMultiUserTimeline(
                productId, startDate, endDate, sortBy, sortDirection);
            return ResponseEntity.ok(timeline);
        } catch (Exception e) {
            logger.error("Error fetching multi-user timeline for product: {}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get user's timeline across all products
     */
    @GetMapping("/timeline/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserAllProductsTimeline(@PathVariable String userId) {
        logger.debug("Fetching timeline for user: {} across all products", userId);
        
        try {
            Map<String, Object> timeline = timelineService.getUserAllProductsTimeline(userId);
            return ResponseEntity.ok(timeline);
        } catch (Exception e) {
            logger.error("Error fetching user timeline for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Review Management Service is healthy");
    }
}