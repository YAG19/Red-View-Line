package com.productreview.notification.model;

import com.productreview.common.model.BaseEntity;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "user_preferences")
public class UserPreference extends BaseEntity {

    @Column(name = "user_id", nullable = false, unique = true, length = 36)
    private String userId;

    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled = true;

    @Column(name = "push_enabled", nullable = false)
    private boolean pushEnabled = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_notification_types", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "notification_type")
    private Set<String> enabledTypes = new HashSet<>();

    public UserPreference() {
        super();
    }

    public UserPreference(String userId) {
        this();
        this.userId = userId;
        this.enabledTypes.add("NEW_REVIEW");
        this.enabledTypes.add("REVIEW_FLAGGED");
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean isEmailEnabled() {
        return emailEnabled;
    }

    public void setEmailEnabled(boolean emailEnabled) {
        this.emailEnabled = emailEnabled;
    }

    public boolean isPushEnabled() {
        return pushEnabled;
    }

    public void setPushEnabled(boolean pushEnabled) {
        this.pushEnabled = pushEnabled;
    }

    public Set<String> getEnabledTypes() {
        return enabledTypes;
    }

    public void setEnabledTypes(Set<String> enabledTypes) {
        this.enabledTypes = enabledTypes;
    }
}
