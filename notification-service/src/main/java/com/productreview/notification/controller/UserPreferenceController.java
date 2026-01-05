package com.productreview.notification.controller;

import com.productreview.notification.model.UserPreference;
import com.productreview.notification.repository.UserPreferenceRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications/preferences")
public class UserPreferenceController {

    private final UserPreferenceRepository preferenceRepository;

    public UserPreferenceController(UserPreferenceRepository preferenceRepository) {
        this.preferenceRepository = preferenceRepository;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserPreference> getPreferences(@PathVariable String userId) {
        return preferenceRepository.findByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(new UserPreference(userId)));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserPreference> updatePreferences(
            @PathVariable String userId,
            @Valid @RequestBody UserPreference preferences) {

        return preferenceRepository.findByUserId(userId)
                .map(existing -> {
                    existing.setEmailEnabled(preferences.isEmailEnabled());
                    existing.setPushEnabled(preferences.isPushEnabled());
                    existing.setEnabledTypes(preferences.getEnabledTypes());
                    return ResponseEntity.ok(preferenceRepository.save(existing));
                })
                .orElseGet(() -> {
                    preferences.setUserId(userId);
                    return ResponseEntity.ok(preferenceRepository.save(preferences));
                });
    }
}
