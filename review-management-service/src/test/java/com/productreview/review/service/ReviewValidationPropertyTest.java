package com.productreview.review.service;

import com.productreview.review.dto.ReviewDto;
import com.productreview.review.model.ReviewSource;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import net.jqwik.time.api.DateTimes;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Property-based tests for review validation and creation
 * Feature: product-review-timeline, Property 5: Review Validation and Creation
 * Validates: Requirements 2.1, 2.2
 */
@Tag("Feature: product-review-timeline, Property 5: Review Validation and Creation")
class ReviewValidationPropertyTest {

    /**
     * Property: For any valid review submission (native or Reddit-sourced), 
     * the system should validate required fields, associate with authenticated users, 
     * and maintain proper timestamps and metadata.
     */
    @Property(tries = 100)
    @Report(Reporting.GENERATED)
    void validReviewsShouldPassValidation(@ForAll("validReviewDto") ReviewDto reviewDto) {
        // Given a validation service
        ReviewValidationService validationService = new ReviewValidationService();
        
        // When a valid review is validated
        // Then no exception should be thrown
        Assertions.assertThatCode(() -> validationService.validateReview(reviewDto))
                .doesNotThrowAnyException();
    }

    /**
     * Property: For any review with missing required fields, 
     * the system should reject the review with appropriate validation errors.
     */
    @Property(tries = 100)
    @Report(Reporting.GENERATED)
    void reviewsWithMissingRequiredFieldsShouldFailValidation(
            @ForAll("reviewDtoWithMissingFields") ReviewDto reviewDto) {
        // Given a validation service
        ReviewValidationService validationService = new ReviewValidationService();
        
        // When a review with missing required fields is validated
        // Then an IllegalArgumentException should be thrown
        Assertions.assertThatThrownBy(() -> validationService.validateReview(reviewDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Review validation failed");
    }

    /**
     * Property: For any review with invalid content (too short, too long, or spam-like), 
     * the system should reject the review with content validation errors.
     */
    @Property(tries = 100)
    @Report(Reporting.GENERATED)
    void reviewsWithInvalidContentShouldFailValidation(
            @ForAll("reviewDtoWithInvalidContent") ReviewDto reviewDto) {
        // Given a validation service
        ReviewValidationService validationService = new ReviewValidationService();
        
        // When a review with invalid content is validated
        // Then an IllegalArgumentException should be thrown
        Assertions.assertThatThrownBy(() -> validationService.validateReview(reviewDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Review validation failed");
    }

    /**
     * Property: For any review with invalid rating (outside 1-5 range), 
     * the system should reject the review with rating validation errors.
     */
    @Property(tries = 100)
    @Report(Reporting.GENERATED)
    void reviewsWithInvalidRatingShouldFailValidation(
            @ForAll("reviewDtoWithInvalidRating") ReviewDto reviewDto) {
        // Given a validation service
        ReviewValidationService validationService = new ReviewValidationService();
        
        // When a review with invalid rating is validated
        // Then an IllegalArgumentException should be thrown
        Assertions.assertThatThrownBy(() -> validationService.validateReview(reviewDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Rating must be between 1 and 5");
    }

    /**
     * Property: For any review with invalid dates (future dates or too old), 
     * the system should reject the review with date validation errors.
     */
    @Property(tries = 100)
    @Report(Reporting.GENERATED)
    void reviewsWithInvalidDatesShouldFailValidation(
            @ForAll("reviewDtoWithInvalidDate") ReviewDto reviewDto) {
        // Given a validation service
        ReviewValidationService validationService = new ReviewValidationService();
        
        // When a review with invalid date is validated
        // Then an IllegalArgumentException should be thrown
        Assertions.assertThatThrownBy(() -> validationService.validateReview(reviewDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Review date");
    }

    /**
     * Property: For any Reddit review with external ID but missing external URL, 
     * the system should reject the review with source validation errors.
     */
    @Property(tries = 100)
    @Report(Reporting.GENERATED)
    void redditReviewsWithExternalIdButMissingUrlShouldFailValidation(
            @ForAll("redditReviewWithMissingUrl") ReviewDto reviewDto) {
        // Given a validation service
        ReviewValidationService validationService = new ReviewValidationService();
        
        // When a Reddit review with external ID but missing URL is validated
        // Then an IllegalArgumentException should be thrown
        Assertions.assertThatThrownBy(() -> validationService.validateReview(reviewDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("External URL is required for Reddit reviews");
    }

    // Generators for valid review DTOs
    @Provide
    Arbitrary<ReviewDto> validReviewDto() {
        return Arbitraries.create(() -> {
            ReviewDto dto = new ReviewDto();
            dto.setUserId("user_" + Arbitraries.strings().alpha().ofLength(8).sample());
            dto.setProductId("product_" + Arbitraries.strings().alpha().ofLength(8).sample());
            dto.setContent("This is a genuine review: " + Arbitraries.strings().withCharRange(' ', '~').ofMinLength(10).ofMaxLength(100).sample());
            dto.setRating(Arbitraries.integers().between(1, 5).sample());
            dto.setReviewDate(LocalDateTime.now().minusDays(Arbitraries.integers().between(1, 365).sample()));
            
            ReviewSource source = Arbitraries.of(ReviewSource.values()).sample();
            dto.setSource(source);
            
            // Only set external fields for Reddit reviews
            if (source == ReviewSource.REDDIT) {
                if (Arbitraries.integers().between(0, 1).sample() == 1) {
                    dto.setExternalId("reddit_" + Arbitraries.strings().alpha().ofLength(10).sample());
                    dto.setExternalUrl("https://reddit.com/r/reviews/" + Arbitraries.strings().alpha().ofLength(10).sample());
                }
            }
            
            return dto;
        });
    }

    // Generators for reviews with missing required fields
    @Provide
    Arbitrary<ReviewDto> reviewDtoWithMissingFields() {
        return Arbitraries.oneOf(
                // Missing user ID
                validReviewDto().map(dto -> {
                    dto.setUserId(null);
                    return dto;
                }),
                // Missing product ID
                validReviewDto().map(dto -> {
                    dto.setProductId(null);
                    return dto;
                }),
                // Missing content
                validReviewDto().map(dto -> {
                    dto.setContent(null);
                    return dto;
                }),
                // Missing rating
                validReviewDto().map(dto -> {
                    dto.setRating(null);
                    return dto;
                }),
                // Missing source
                validReviewDto().map(dto -> {
                    dto.setSource(null);
                    return dto;
                }),
                // Empty user ID
                validReviewDto().map(dto -> {
                    dto.setUserId("");
                    return dto;
                }),
                // Empty product ID
                validReviewDto().map(dto -> {
                    dto.setProductId("");
                    return dto;
                }),
                // Empty content
                validReviewDto().map(dto -> {
                    dto.setContent("");
                    return dto;
                })
        );
    }

    // Generators for reviews with invalid content
    @Provide
    Arbitrary<ReviewDto> reviewDtoWithInvalidContent() {
        return Arbitraries.oneOf(
                // Content too short
                validReviewDto().map(dto -> {
                    dto.setContent("short");
                    return dto;
                }),
                // Content too long
                validReviewDto().map(dto -> {
                    dto.setContent("a".repeat(5001));
                    return dto;
                }),
                // Whitespace-only content
                validReviewDto().map(dto -> {
                    dto.setContent("   \n\t   ");
                    return dto;
                }),
                // Spam-like content
                validReviewDto().map(dto -> {
                    dto.setContent("Buy now! Limited time offer! Click here for free money!");
                    return dto;
                }),
                // Excessive repeated characters
                validReviewDto().map(dto -> {
                    dto.setContent("This product is sooooooo good!!!!!!");
                    return dto;
                }),
                // Excessive capitalization
                validReviewDto().map(dto -> {
                    dto.setContent("THIS PRODUCT IS ABSOLUTELY AMAZING AND EVERYONE SHOULD BUY IT RIGHT NOW");
                    return dto;
                })
        );
    }

    // Generators for reviews with invalid ratings
    @Provide
    Arbitrary<ReviewDto> reviewDtoWithInvalidRating() {
        return Arbitraries.oneOf(
                // Rating too low
                validReviewDto().map(dto -> {
                    dto.setRating(0);
                    return dto;
                }),
                // Rating too high
                validReviewDto().map(dto -> {
                    dto.setRating(6);
                    return dto;
                }),
                // Negative rating
                validReviewDto().map(dto -> {
                    dto.setRating(-1);
                    return dto;
                }),
                // Very high rating
                validReviewDto().map(dto -> {
                    dto.setRating(100);
                    return dto;
                })
        );
    }

    // Generators for reviews with invalid dates
    @Provide
    Arbitrary<ReviewDto> reviewDtoWithInvalidDate() {
        return Arbitraries.oneOf(
                // Future date (more than 1 day)
                validReviewDto().map(dto -> {
                    dto.setReviewDate(LocalDateTime.now().plusDays(2));
                    return dto;
                }),
                // Very old date (more than 10 years)
                validReviewDto().map(dto -> {
                    dto.setReviewDate(LocalDateTime.now().minusYears(11));
                    return dto;
                })
        );
    }

    // Generator for Reddit reviews with external ID but missing URL
    @Provide
    Arbitrary<ReviewDto> redditReviewWithMissingUrl() {
        return validReviewDto().map(dto -> {
            dto.setSource(ReviewSource.REDDIT);
            dto.setExternalId("reddit_post_123");
            dto.setExternalUrl(null); // Missing URL
            return dto;
        });
    }
}