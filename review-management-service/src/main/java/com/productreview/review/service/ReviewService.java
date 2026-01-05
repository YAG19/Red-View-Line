package com.productreview.review.service;

import com.productreview.review.dto.ReviewDto;
import com.productreview.review.model.Review;
import com.productreview.review.model.ReviewSource;
import com.productreview.review.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewService {

    private static final Logger logger = LoggerFactory.getLogger(ReviewService.class);

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final ReviewValidationService validationService;
    private final ReviewTimelineService timelineService;

    @Autowired
    public ReviewService(ReviewRepository reviewRepository,
                        ReviewMapper reviewMapper,
                        ReviewValidationService validationService,
                        ReviewTimelineService timelineService) {
        this.reviewRepository = reviewRepository;
        this.reviewMapper = reviewMapper;
        this.validationService = validationService;
        this.timelineService = timelineService;
    }

    /**
     * Create a new review
     */
    @CacheEvict(value = {"reviews", "review-timelines"}, allEntries = true)
    public ReviewDto createReview(ReviewDto reviewDto) {
        logger.info("Creating new review for user: {} and product: {}", reviewDto.getUserId(), reviewDto.getProductId());
        
        // Validate the review
        validationService.validateReview(reviewDto);
        
        // Check for duplicate reviews if external ID is provided
        if (StringUtils.hasText(reviewDto.getExternalId()) && reviewDto.getSource() != null) {
            Optional<Review> existingReview = reviewRepository.findByExternalIdAndSource(
                    reviewDto.getExternalId(), reviewDto.getSource());
            if (existingReview.isPresent()) {
                logger.warn("Review with external ID {} already exists", reviewDto.getExternalId());
                throw new IllegalArgumentException("Review with external ID already exists");
            }
        }
        
        Review review = reviewMapper.toEntity(reviewDto);
        
        // Set review date if not provided
        if (review.getReviewDate() == null) {
            review.setReviewDate(LocalDateTime.now());
        }
        
        // Set default values
        if (review.getIsVerified() == null) {
            review.setIsVerified(false);
        }
        if (review.getIsFlagged() == null) {
            review.setIsFlagged(false);
        }
        if (review.getHelpfulCount() == null) {
            review.setHelpfulCount(0);
        }
        if (review.getUnhelpfulCount() == null) {
            review.setUnhelpfulCount(0);
        }
        
        Review savedReview = reviewRepository.save(review);
        logger.info("Review created successfully with ID: {}", savedReview.getId());
        
        // Update timeline asynchronously
        try {
            timelineService.updateTimelineForReview(savedReview);
        } catch (Exception e) {
            logger.error("Failed to update timeline for review: {}", savedReview.getId(), e);
            // Don't fail the review creation if timeline update fails
        }
        
        return reviewMapper.toDto(savedReview);
    }

    /**
     * Get review by ID
     */
    @Cacheable(value = "reviews", key = "#id")
    @Transactional(readOnly = true)
    public Optional<ReviewDto> getReviewById(String id) {
        logger.debug("Fetching review by ID: {}", id);
        return reviewRepository.findById(id)
                .map(reviewMapper::toDto);
    }

    /**
     * Update an existing review
     */
    @CacheEvict(value = {"reviews", "review-timelines"}, allEntries = true)
    public Optional<ReviewDto> updateReview(String id, ReviewDto reviewDto) {
        logger.info("Updating review with ID: {}", id);
        
        return reviewRepository.findById(id)
                .map(existingReview -> {
                    // Validate the updated review
                    validationService.validateReview(reviewDto);
                    
                    // Update fields
                    existingReview.setContent(reviewDto.getContent());
                    existingReview.setRating(reviewDto.getRating());
                    
                    if (reviewDto.getReviewDate() != null) {
                        existingReview.setReviewDate(reviewDto.getReviewDate());
                    }
                    
                    if (reviewDto.getSentimentData() != null) {
                        existingReview.setSentimentData(reviewDto.getSentimentData());
                    }
                    
                    Review updatedReview = reviewRepository.save(existingReview);
                    logger.info("Review updated successfully: {}", updatedReview.getId());
                    
                    // Update timeline
                    try {
                        timelineService.updateTimelineForReview(updatedReview);
                    } catch (Exception e) {
                        logger.error("Failed to update timeline for review: {}", updatedReview.getId(), e);
                    }
                    
                    return reviewMapper.toDto(updatedReview);
                });
    }

    /**
     * Delete a review
     */
    @CacheEvict(value = {"reviews", "review-timelines"}, allEntries = true)
    public boolean deleteReview(String id) {
        logger.info("Deleting review with ID: {}", id);
        
        return reviewRepository.findById(id)
                .map(review -> {
                    reviewRepository.delete(review);
                    logger.info("Review deleted successfully: {}", id);
                    
                    // Update timeline
                    try {
                        timelineService.updateTimelineAfterReviewDeletion(review);
                    } catch (Exception e) {
                        logger.error("Failed to update timeline after review deletion: {}", id, e);
                    }
                    
                    return true;
                })
                .orElse(false);
    }

    /**
     * Get reviews by user ID
     */
    @Transactional(readOnly = true)
    public Page<ReviewDto> getReviewsByUserId(String userId, int page, int size, String sortBy, String sortDirection) {
        logger.debug("Fetching reviews for user: {}", userId);
        
        Pageable pageable = createPageable(page, size, sortBy, sortDirection);
        Page<Review> reviewPage = reviewRepository.findByUserIdOrderByReviewDateDesc(userId, pageable);
        
        return reviewPage.map(reviewMapper::toDto);
    }

    /**
     * Get reviews by product ID
     */
    @Transactional(readOnly = true)
    public Page<ReviewDto> getReviewsByProductId(String productId, int page, int size, String sortBy, String sortDirection) {
        logger.debug("Fetching reviews for product: {}", productId);
        
        Pageable pageable = createPageable(page, size, sortBy, sortDirection);
        Page<Review> reviewPage = reviewRepository.findByProductIdOrderByReviewDateDesc(productId, pageable);
        
        return reviewPage.map(reviewMapper::toDto);
    }

    /**
     * Get reviews by user and product (timeline)
     */
    @Transactional(readOnly = true)
    public List<ReviewDto> getReviewsByUserAndProduct(String userId, String productId) {
        logger.debug("Fetching reviews for user: {} and product: {}", userId, productId);
        
        List<Review> reviews = reviewRepository.findByUserIdAndProductIdOrderByReviewDateAsc(userId, productId);
        return reviews.stream()
                .map(reviewMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Flag a review
     */
    @CacheEvict(value = "reviews", key = "#id")
    public boolean flagReview(String id, String reason) {
        logger.info("Flagging review with ID: {} for reason: {}", id, reason);
        
        return reviewRepository.findById(id)
                .map(review -> {
                    review.setIsFlagged(true);
                    review.setFlagReason(reason);
                    reviewRepository.save(review);
                    logger.info("Review flagged successfully: {}", id);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Verify a review
     */
    @CacheEvict(value = "reviews", key = "#id")
    public boolean verifyReview(String id) {
        logger.info("Verifying review with ID: {}", id);
        
        return reviewRepository.findById(id)
                .map(review -> {
                    review.setIsVerified(true);
                    reviewRepository.save(review);
                    logger.info("Review verified successfully: {}", id);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Mark review as helpful
     */
    @CacheEvict(value = "reviews", key = "#id")
    public boolean markReviewHelpful(String id) {
        logger.debug("Marking review as helpful: {}", id);
        
        return reviewRepository.findById(id)
                .map(review -> {
                    review.setHelpfulCount(review.getHelpfulCount() + 1);
                    reviewRepository.save(review);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Mark review as unhelpful
     */
    @CacheEvict(value = "reviews", key = "#id")
    public boolean markReviewUnhelpful(String id) {
        logger.debug("Marking review as unhelpful: {}", id);
        
        return reviewRepository.findById(id)
                .map(review -> {
                    review.setUnhelpfulCount(review.getUnhelpfulCount() + 1);
                    reviewRepository.save(review);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Get review statistics for a product
     */
    @Transactional(readOnly = true)
    public ReviewStatistics getProductReviewStatistics(String productId) {
        logger.debug("Fetching review statistics for product: {}", productId);
        
        Long reviewCount = reviewRepository.countByProductId(productId);
        Double averageRating = reviewRepository.getAverageRatingByProductId(productId);
        
        return new ReviewStatistics(reviewCount, averageRating != null ? averageRating : 0.0);
    }

    private Pageable createPageable(int page, int size, String sortBy, String sortDirection) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
        
        Sort sort = Sort.by(direction, sortBy != null ? sortBy : "reviewDate");
        return PageRequest.of(page, size, sort);
    }

    /**
     * Inner class for review statistics
     */
    public static class ReviewStatistics {
        private final Long reviewCount;
        private final Double averageRating;

        public ReviewStatistics(Long reviewCount, Double averageRating) {
            this.reviewCount = reviewCount;
            this.averageRating = averageRating;
        }

        public Long getReviewCount() {
            return reviewCount;
        }

        public Double getAverageRating() {
            return averageRating;
        }
    }
}