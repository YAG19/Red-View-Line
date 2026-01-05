package com.productreview.review.service;

import com.productreview.review.dto.ReviewDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ReviewValidationService {

    private static final Logger logger = LoggerFactory.getLogger(ReviewValidationService.class);

    // Patterns for content validation
    private static final Pattern SPAM_PATTERN = Pattern.compile(
            "(?i).*(buy now|click here|free money|guaranteed|limited time|act now|call now).*");
    
    private static final Pattern PROFANITY_PATTERN = Pattern.compile(
            "(?i).*(damn|hell|crap|stupid|idiot|moron).*"); // Basic profanity filter
    
    private static final int MIN_CONTENT_LENGTH = 10;
    private static final int MAX_CONTENT_LENGTH = 5000;
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    /**
     * Validate a review DTO
     */
    public void validateReview(ReviewDto reviewDto) {
        logger.debug("Validating review for user: {} and product: {}", reviewDto.getUserId(), reviewDto.getProductId());
        
        List<String> validationErrors = new ArrayList<>();
        
        // Validate required fields
        validateRequiredFields(reviewDto, validationErrors);
        
        // Validate content
        validateContent(reviewDto.getContent(), validationErrors);
        
        // Validate rating
        validateRating(reviewDto.getRating(), validationErrors);
        
        // Validate review date
        validateReviewDate(reviewDto.getReviewDate(), validationErrors);
        
        // Validate source
        validateSource(reviewDto, validationErrors);
        
        // Check for spam content
        validateSpamContent(reviewDto.getContent(), validationErrors);
        
        // Check for profanity (optional - could be configurable)
        validateProfanity(reviewDto.getContent(), validationErrors);
        
        if (!validationErrors.isEmpty()) {
            String errorMessage = "Review validation failed: " + String.join(", ", validationErrors);
            logger.warn("Review validation failed for user: {} - {}", reviewDto.getUserId(), errorMessage);
            throw new IllegalArgumentException(errorMessage);
        }
        
        logger.debug("Review validation passed for user: {}", reviewDto.getUserId());
    }

    private void validateRequiredFields(ReviewDto reviewDto, List<String> errors) {
        if (!StringUtils.hasText(reviewDto.getUserId())) {
            errors.add("User ID is required");
        }
        
        if (!StringUtils.hasText(reviewDto.getProductId())) {
            errors.add("Product ID is required");
        }
        
        if (!StringUtils.hasText(reviewDto.getContent())) {
            errors.add("Review content is required");
        }
        
        if (reviewDto.getRating() == null) {
            errors.add("Rating is required");
        }
        
        if (reviewDto.getSource() == null) {
            errors.add("Review source is required");
        }
    }

    private void validateContent(String content, List<String> errors) {
        if (!StringUtils.hasText(content)) {
            return; // Already handled in required fields validation
        }
        
        String trimmedContent = content.trim();
        
        if (trimmedContent.length() < MIN_CONTENT_LENGTH) {
            errors.add("Review content must be at least " + MIN_CONTENT_LENGTH + " characters long");
        }
        
        if (trimmedContent.length() > MAX_CONTENT_LENGTH) {
            errors.add("Review content must not exceed " + MAX_CONTENT_LENGTH + " characters");
        }
        
        // Check for empty or whitespace-only content
        if (isContentEmpty(trimmedContent)) {
            errors.add("Review content cannot be empty or contain only whitespace");
        }
        
        // Check for repeated characters (potential spam)
        if (hasExcessiveRepeatedCharacters(trimmedContent)) {
            errors.add("Review content contains excessive repeated characters");
        }
    }

    private void validateRating(Integer rating, List<String> errors) {
        if (rating == null) {
            return; // Already handled in required fields validation
        }
        
        if (rating < MIN_RATING || rating > MAX_RATING) {
            errors.add("Rating must be between " + MIN_RATING + " and " + MAX_RATING);
        }
    }

    private void validateReviewDate(LocalDateTime reviewDate, List<String> errors) {
        if (reviewDate == null) {
            return; // Review date is optional, will be set to current time if not provided
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime maxFutureDate = now.plusDays(1); // Allow up to 1 day in the future for timezone differences
        LocalDateTime minPastDate = now.minusYears(10); // Don't allow reviews older than 10 years
        
        if (reviewDate.isAfter(maxFutureDate)) {
            errors.add("Review date cannot be in the future");
        }
        
        if (reviewDate.isBefore(minPastDate)) {
            errors.add("Review date cannot be older than 10 years");
        }
    }

    private void validateSource(ReviewDto reviewDto, List<String> errors) {
        if (reviewDto.getSource() == null) {
            return; // Already handled in required fields validation
        }
        
        // If external ID is provided, external source should also be provided for Reddit reviews
        if (StringUtils.hasText(reviewDto.getExternalId()) && 
            reviewDto.getSource().name().equals("REDDIT") && 
            !StringUtils.hasText(reviewDto.getExternalUrl())) {
            errors.add("External URL is required for Reddit reviews with external ID");
        }
    }

    private void validateSpamContent(String content, List<String> errors) {
        if (!StringUtils.hasText(content)) {
            return;
        }
        
        if (SPAM_PATTERN.matcher(content).matches()) {
            errors.add("Review content appears to contain spam");
        }
        
        // Check for excessive capitalization
        if (hasExcessiveCapitalization(content)) {
            errors.add("Review content contains excessive capitalization");
        }
        
        // Check for excessive punctuation
        if (hasExcessivePunctuation(content)) {
            errors.add("Review content contains excessive punctuation");
        }
    }

    private void validateProfanity(String content, List<String> errors) {
        if (!StringUtils.hasText(content)) {
            return;
        }
        
        if (PROFANITY_PATTERN.matcher(content).matches()) {
            logger.warn("Review content contains potential profanity");
            // Note: This is a basic implementation. In production, you might want to:
            // 1. Use a more sophisticated profanity filter
            // 2. Make this configurable
            // 3. Flag for moderation instead of rejecting
        }
    }

    private boolean isContentEmpty(String content) {
        return content.replaceAll("\\s+", "").isEmpty();
    }

    private boolean hasExcessiveRepeatedCharacters(String content) {
        // Check for more than 5 consecutive identical characters
        return Pattern.compile("(.)\\1{5,}").matcher(content).find();
    }

    private boolean hasExcessiveCapitalization(String content) {
        if (content.length() < 10) {
            return false; // Too short to determine
        }
        
        long uppercaseCount = content.chars()
                .filter(Character::isUpperCase)
                .count();
        
        double uppercaseRatio = (double) uppercaseCount / content.length();
        return uppercaseRatio > 0.7; // More than 70% uppercase
    }

    private boolean hasExcessivePunctuation(String content) {
        // Check for more than 5 consecutive punctuation marks
        return Pattern.compile("[!?.,;:]{6,}").matcher(content).find();
    }

    /**
     * Validate review for updates (less strict than creation)
     */
    public void validateReviewUpdate(ReviewDto reviewDto) {
        logger.debug("Validating review update for ID: {}", reviewDto.getId());
        
        List<String> validationErrors = new ArrayList<>();
        
        // Only validate content and rating for updates
        if (StringUtils.hasText(reviewDto.getContent())) {
            validateContent(reviewDto.getContent(), validationErrors);
            validateSpamContent(reviewDto.getContent(), validationErrors);
        }
        
        if (reviewDto.getRating() != null) {
            validateRating(reviewDto.getRating(), validationErrors);
        }
        
        if (!validationErrors.isEmpty()) {
            String errorMessage = "Review update validation failed: " + String.join(", ", validationErrors);
            logger.warn("Review update validation failed for ID: {} - {}", reviewDto.getId(), errorMessage);
            throw new IllegalArgumentException(errorMessage);
        }
        
        logger.debug("Review update validation passed for ID: {}", reviewDto.getId());
    }
}