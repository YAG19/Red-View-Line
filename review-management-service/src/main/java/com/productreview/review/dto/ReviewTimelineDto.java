package com.productreview.review.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ReviewTimelineDto {

    private String id;
    private String userId;
    private String productId;
    private Map<String, Object> timelineData;
    private Integer reviewCount;
    private Double averageRating;
    private String sentimentTrend;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime firstReviewDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime latestReviewDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastUpdated;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    // Additional fields for timeline display
    private List<ReviewDto> reviews;
    private Map<String, Object> analytics;

    // Constructors
    public ReviewTimelineDto() {}

    public ReviewTimelineDto(String userId, String productId) {
        this.userId = userId;
        this.productId = productId;
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Map<String, Object> getTimelineData() {
        return timelineData;
    }

    public void setTimelineData(Map<String, Object> timelineData) {
        this.timelineData = timelineData;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public String getSentimentTrend() {
        return sentimentTrend;
    }

    public void setSentimentTrend(String sentimentTrend) {
        this.sentimentTrend = sentimentTrend;
    }

    public LocalDateTime getFirstReviewDate() {
        return firstReviewDate;
    }

    public void setFirstReviewDate(LocalDateTime firstReviewDate) {
        this.firstReviewDate = firstReviewDate;
    }

    public LocalDateTime getLatestReviewDate() {
        return latestReviewDate;
    }

    public void setLatestReviewDate(LocalDateTime latestReviewDate) {
        this.latestReviewDate = latestReviewDate;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ReviewDto> getReviews() {
        return reviews;
    }

    public void setReviews(List<ReviewDto> reviews) {
        this.reviews = reviews;
    }

    public Map<String, Object> getAnalytics() {
        return analytics;
    }

    public void setAnalytics(Map<String, Object> analytics) {
        this.analytics = analytics;
    }

    @Override
    public String toString() {
        return "ReviewTimelineDto{" +
                "id='" + id + '\'' +
                ", userId='" + userId + '\'' +
                ", productId='" + productId + '\'' +
                ", reviewCount=" + reviewCount +
                ", averageRating=" + averageRating +
                ", sentimentTrend='" + sentimentTrend + '\'' +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}