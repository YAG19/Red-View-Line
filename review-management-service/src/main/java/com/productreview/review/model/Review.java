package com.productreview.review.model;

import com.productreview.common.model.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "reviews", indexes = {
    @Index(name = "idx_review_user_id", columnList = "user_id"),
    @Index(name = "idx_review_product_id", columnList = "product_id"),
    @Index(name = "idx_review_date", columnList = "review_date"),
    @Index(name = "idx_review_source", columnList = "source"),
    @Index(name = "idx_review_rating", columnList = "rating")
})
public class Review extends BaseEntity {

    @NotBlank(message = "User ID is required")
    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @NotBlank(message = "Product ID is required")
    @Column(name = "product_id", nullable = false, length = 36)
    private String productId;

    @NotBlank(message = "Review content is required")
    @Size(max = 5000, message = "Review content must not exceed 5000 characters")
    @Column(name = "content", nullable = false, length = 5000)
    private String content;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must not exceed 5")
    @Column(name = "rating", nullable = false)
    private Integer rating;

    @NotNull(message = "Review date is required")
    @Column(name = "review_date", nullable = false)
    private LocalDateTime reviewDate;

    @NotNull(message = "Source is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private ReviewSource source;

    @Column(name = "external_id", length = 255)
    private String externalId;

    @Column(name = "external_url", length = 500)
    private String externalUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "sentiment_data", columnDefinition = "jsonb")
    private Map<String, Object> sentimentData;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = false;

    @Column(name = "is_flagged", nullable = false)
    private Boolean isFlagged = false;

    @Size(max = 500, message = "Flag reason must not exceed 500 characters")
    @Column(name = "flag_reason", length = 500)
    private String flagReason;

    @Column(name = "helpful_count", nullable = false)
    private Integer helpfulCount = 0;

    @Column(name = "unhelpful_count", nullable = false)
    private Integer unhelpfulCount = 0;

    // Constructors
    public Review() {
        super();
    }

    public Review(String userId, String productId, String content, Integer rating, ReviewSource source) {
        this.userId = userId;
        this.productId = productId;
        this.content = content;
        this.rating = rating;
        this.source = source;
        this.reviewDate = LocalDateTime.now();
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public LocalDateTime getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDateTime reviewDate) {
        this.reviewDate = reviewDate;
    }

    public ReviewSource getSource() {
        return source;
    }

    public void setSource(ReviewSource source) {
        this.source = source;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getExternalUrl() {
        return externalUrl;
    }

    public void setExternalUrl(String externalUrl) {
        this.externalUrl = externalUrl;
    }

    public Map<String, Object> getSentimentData() {
        return sentimentData;
    }

    public void setSentimentData(Map<String, Object> sentimentData) {
        this.sentimentData = sentimentData;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public Boolean getIsFlagged() {
        return isFlagged;
    }

    public void setIsFlagged(Boolean isFlagged) {
        this.isFlagged = isFlagged;
    }

    public String getFlagReason() {
        return flagReason;
    }

    public void setFlagReason(String flagReason) {
        this.flagReason = flagReason;
    }

    public Integer getHelpfulCount() {
        return helpfulCount;
    }

    public void setHelpfulCount(Integer helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public Integer getUnhelpfulCount() {
        return unhelpfulCount;
    }

    public void setUnhelpfulCount(Integer unhelpfulCount) {
        this.unhelpfulCount = unhelpfulCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Review review = (Review) o;
        return Objects.equals(userId, review.userId) && 
               Objects.equals(productId, review.productId) &&
               Objects.equals(externalId, review.externalId) &&
               Objects.equals(source, review.source);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), userId, productId, externalId, source);
    }

    @Override
    public String toString() {
        return "Review{" +
                "id='" + getId() + '\'' +
                ", userId='" + userId + '\'' +
                ", productId='" + productId + '\'' +
                ", rating=" + rating +
                ", source=" + source +
                ", reviewDate=" + reviewDate +
                ", isVerified=" + isVerified +
                ", isFlagged=" + isFlagged +
                ", createdAt=" + getCreatedAt() +
                '}';
    }
}