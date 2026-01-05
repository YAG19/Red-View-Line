package com.productreview.review.service;

import com.productreview.review.dto.ReviewTimelineDto;
import com.productreview.review.model.ReviewTimeline;
import org.springframework.stereotype.Component;

@Component
public class ReviewTimelineMapper {

    /**
     * Convert ReviewTimeline entity to ReviewTimelineDto
     */
    public ReviewTimelineDto toDto(ReviewTimeline timeline) {
        if (timeline == null) {
            return null;
        }

        ReviewTimelineDto dto = new ReviewTimelineDto();
        dto.setId(timeline.getId());
        dto.setUserId(timeline.getUserId());
        dto.setProductId(timeline.getProductId());
        dto.setTimelineData(timeline.getTimelineData());
        dto.setReviewCount(timeline.getReviewCount());
        dto.setAverageRating(timeline.getAverageRating());
        dto.setSentimentTrend(timeline.getSentimentTrend());
        dto.setFirstReviewDate(timeline.getFirstReviewDate());
        dto.setLatestReviewDate(timeline.getLatestReviewDate());
        dto.setLastUpdated(timeline.getLastUpdated());
        dto.setCreatedAt(timeline.getCreatedAt());
        dto.setUpdatedAt(timeline.getUpdatedAt());

        return dto;
    }

    /**
     * Convert ReviewTimelineDto to ReviewTimeline entity
     */
    public ReviewTimeline toEntity(ReviewTimelineDto dto) {
        if (dto == null) {
            return null;
        }

        ReviewTimeline timeline = new ReviewTimeline();
        timeline.setId(dto.getId());
        timeline.setUserId(dto.getUserId());
        timeline.setProductId(dto.getProductId());
        timeline.setTimelineData(dto.getTimelineData());
        timeline.setReviewCount(dto.getReviewCount());
        timeline.setAverageRating(dto.getAverageRating());
        timeline.setSentimentTrend(dto.getSentimentTrend());
        timeline.setFirstReviewDate(dto.getFirstReviewDate());
        timeline.setLatestReviewDate(dto.getLatestReviewDate());
        timeline.setLastUpdated(dto.getLastUpdated());

        return timeline;
    }

    /**
     * Update existing ReviewTimeline entity with data from ReviewTimelineDto
     */
    public void updateEntity(ReviewTimeline timeline, ReviewTimelineDto dto) {
        if (timeline == null || dto == null) {
            return;
        }

        timeline.setUserId(dto.getUserId());
        timeline.setProductId(dto.getProductId());
        timeline.setTimelineData(dto.getTimelineData());
        timeline.setReviewCount(dto.getReviewCount());
        timeline.setAverageRating(dto.getAverageRating());
        timeline.setSentimentTrend(dto.getSentimentTrend());
        timeline.setFirstReviewDate(dto.getFirstReviewDate());
        timeline.setLatestReviewDate(dto.getLatestReviewDate());
        timeline.setLastUpdated(dto.getLastUpdated());
    }
}