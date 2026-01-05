package com.productreview.review.service;

import com.productreview.review.dto.ReviewDto;
import com.productreview.review.model.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    /**
     * Convert Review entity to ReviewDto
     */
    public ReviewDto toDto(Review review) {
        if (review == null) {
            return null;
        }

        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setUserId(review.getUserId());
        dto.setProductId(review.getProductId());
        dto.setContent(review.getContent());
        dto.setRating(review.getRating());
        dto.setReviewDate(review.getReviewDate());
        dto.setSource(review.getSource());
        dto.setExternalId(review.getExternalId());
        dto.setExternalUrl(review.getExternalUrl());
        dto.setSentimentData(review.getSentimentData());
        dto.setIsVerified(review.getIsVerified());
        dto.setIsFlagged(review.getIsFlagged());
        dto.setFlagReason(review.getFlagReason());
        dto.setHelpfulCount(review.getHelpfulCount());
        dto.setUnhelpfulCount(review.getUnhelpfulCount());
        dto.setCreatedAt(review.getCreatedAt());
        dto.setUpdatedAt(review.getUpdatedAt());

        return dto;
    }

    /**
     * Convert ReviewDto to Review entity
     */
    public Review toEntity(ReviewDto dto) {
        if (dto == null) {
            return null;
        }

        Review review = new Review();
        review.setId(dto.getId());
        review.setUserId(dto.getUserId());
        review.setProductId(dto.getProductId());
        review.setContent(dto.getContent());
        review.setRating(dto.getRating());
        review.setReviewDate(dto.getReviewDate());
        review.setSource(dto.getSource());
        review.setExternalId(dto.getExternalId());
        review.setExternalUrl(dto.getExternalUrl());
        review.setSentimentData(dto.getSentimentData());
        review.setIsVerified(dto.getIsVerified());
        review.setIsFlagged(dto.getIsFlagged());
        review.setFlagReason(dto.getFlagReason());
        review.setHelpfulCount(dto.getHelpfulCount());
        review.setUnhelpfulCount(dto.getUnhelpfulCount());

        return review;
    }

    /**
     * Update existing Review entity with data from ReviewDto
     */
    public void updateEntity(Review review, ReviewDto dto) {
        if (review == null || dto == null) {
            return;
        }

        review.setUserId(dto.getUserId());
        review.setProductId(dto.getProductId());
        review.setContent(dto.getContent());
        review.setRating(dto.getRating());
        review.setReviewDate(dto.getReviewDate());
        review.setSource(dto.getSource());
        review.setExternalId(dto.getExternalId());
        review.setExternalUrl(dto.getExternalUrl());
        review.setSentimentData(dto.getSentimentData());
        
        if (dto.getIsVerified() != null) {
            review.setIsVerified(dto.getIsVerified());
        }
        if (dto.getIsFlagged() != null) {
            review.setIsFlagged(dto.getIsFlagged());
        }
        if (dto.getFlagReason() != null) {
            review.setFlagReason(dto.getFlagReason());
        }
        if (dto.getHelpfulCount() != null) {
            review.setHelpfulCount(dto.getHelpfulCount());
        }
        if (dto.getUnhelpfulCount() != null) {
            review.setUnhelpfulCount(dto.getUnhelpfulCount());
        }
    }
}