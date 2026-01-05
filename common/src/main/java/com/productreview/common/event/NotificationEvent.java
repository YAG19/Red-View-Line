package com.productreview.common.event;

import java.util.Map;

public class NotificationEvent extends BaseEvent {
    private String recipientId;
    private String type; // e.g., "NEW_REVIEW", "REVIEW_FLAGGED"
    private String message;
    private Map<String, Object> metadata;

    public NotificationEvent() {
        super();
    }

    // Getters and Setters
    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}
