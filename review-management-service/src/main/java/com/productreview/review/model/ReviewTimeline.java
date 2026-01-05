package com.productreview.review.model;

import com.productreview.common.model.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "review_timelines", indexes = {
    @Index(name = "idx_timeline_user_id", columnList = "user_id"),
    @Index(name = "idx_timeline_product_id", columnList = "product_id"),
    @Index(name = "idx_timeline_user_product", columnList = "user_id, product_id", unique = true),
    @Index(name = "idx_timeline_last_updated", columnList = "last_updated")
})
public class ReviewTimeline extends BaseEntity {

    @NotBlank(message = "User ID is required")
    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @NotBlank(message = "Product ID is required")
    @Column(name = "product_id", nullable = false, length = 36)
    private String productId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "timeline_data", columnDefinition = "jsonb")
    private Map<String, Object> timelineData;

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount = 0;

    @Column(name = "first_review_date")
    private LocalDateTime firstReviewDate;

    @Column(name = "latest_review_date")
    private LocalDateTime latestReviewDate;

    @Column(name = "average_rating")
    private Double averageRating;

    @Column(name = "sentiment_trend", length = 20)
    private String sentimentTrend;

    // Constructors
    public ReviewTimeline() {
        super();
        this.lastUpdated = LocalDateTime.now();
    }

    public ReviewTimeline(String userId, String productId) {
        this();
        this.userId = userId;
        this.productId = productId;
    }

    // Getters and Setters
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

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ReviewTimeline that = (ReviewTimeline) o;
        return Objects.equals(userId, that.userId) && 
               Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), userId, productId);
    }

    @Override
    public String toString() {
        return "ReviewTimeline{" +
                "id='" + getId() + '\'' +
                ", userId='" + userId + '\'' +
                ", productId='" + productId + '\'' +
                ", reviewCount=" + reviewCount +
                ", averageRating=" + averageRating +
                ", sentimentTrend='" + sentimentTrend + '\'' +
                ", lastUpdated=" + lastUpdated +
                ", createdAt=" + getCreatedAt() +
                '}';
    }
}