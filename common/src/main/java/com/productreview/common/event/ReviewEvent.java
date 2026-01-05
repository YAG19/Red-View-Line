package com.productreview.common.event;

public class ReviewEvent extends BaseEvent {
    public enum ReviewEventType {
        CREATED, UPDATED, DELETED
    }

    private String reviewId;
    private String userId;
    private String productId;
    private Integer rating;
    private String content;
    private ReviewEventType eventType;

    public ReviewEvent() {
        super();
    }

    // Getters and Setters
    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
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

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public ReviewEventType getEventType() {
        return eventType;
    }

    public void setEventType(ReviewEventType eventType) {
        this.eventType = eventType;
    }
}
